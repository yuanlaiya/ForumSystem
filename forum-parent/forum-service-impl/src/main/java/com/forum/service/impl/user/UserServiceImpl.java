package com.forum.service.impl.user;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.forum.common.exception.BusinessException;
import com.forum.common.utils.JwtUtil;
import com.forum.dao.mapper.UserMapper;
import com.forum.model.dto.LoginDTO;
import com.forum.model.dto.RegisterDTO;
import com.forum.model.entity.User;
import com.forum.model.vo.LoginVO;
import com.forum.model.vo.UserVO;
import com.forum.service.api.UserService;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final StringRedisTemplate redisTemplate;
    private final RedissonClient redissonClient;
    private final RabbitTemplate rabbitTemplate;

    private static final String USER_LOCK_PREFIX = "user:lock:";
    private static final String USER_TOKEN_PREFIX = "user:token:";
    private static final String USER_REFRESH_TOKEN_PREFIX = "user:refresh:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean register(RegisterDTO registerDTO) {
        String username = registerDTO.getUsername();
        
        // 分布式锁防止重复注册
        RLock lock = redissonClient.getLock(USER_LOCK_PREFIX + username);
        if (!lock.tryLock()) {
            throw new BusinessException("系统繁忙，请稍后重试");
        }
        
        try {
            // 检查用户名是否存在
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getUsername, username);
            User existUser = userMapper.selectOne(queryWrapper);
            if (existUser != null) {
                throw new BusinessException("用户名已存在");
            }

            // 创建用户
            User user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
            user.setNickname(registerDTO.getNickname());
            user.setEmail(registerDTO.getEmail());
            user.setAvatar(registerDTO.getAvatar());
            user.setStatus(1); // 正常状态
            user.setRole("USER"); // 默认普通用户
            
            int result = userMapper.insert(user);
            
            // 发送注册成功消息到 MQ
            rabbitTemplate.convertAndSend("forum.user.register", user.getId());
            
            return result > 0;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public LoginVO login(LoginDTO loginDTO, String ip) {
        String username = loginDTO.getUsername();
        
        // 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = userMapper.selectOne(queryWrapper);
        
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 检查密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        
        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        
        // 生成 Token
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getUsername(), user.getRole());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());
        
        // 存储 Token 到 Redis (双 Token 机制)
        long accessExpireTime = jwtUtil.getAccessTokenExpiration();
        long refreshExpireTime = jwtUtil.getRefreshTokenExpiration();
        
        redisTemplate.opsForValue().set(USER_TOKEN_PREFIX + user.getId(), accessToken, accessExpireTime, TimeUnit.MILLISECONDS);
        redisTemplate.opsForValue().set(USER_REFRESH_TOKEN_PREFIX + user.getId(), refreshToken, refreshExpireTime, TimeUnit.MILLISECONDS);
        
        // 更新最后登录时间和 IP
        user.setLastLoginIp(ip);
        userMapper.updateById(user);
        
        LoginVO loginVO = new LoginVO();
        loginVO.setUserId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setNickname(user.getNickname());
        loginVO.setAvatar(user.getAvatar());
        loginVO.setRole(user.getRole());
        loginVO.setAccessToken(accessToken);
        loginVO.setRefreshToken(refreshToken);
        loginVO.setExpiresIn(accessExpireTime / 1000);
        
        return loginVO;
    }

    @Override
    public LoginVO refreshToken(String refreshToken) {
        // 验证 Refresh Token
        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        String username = jwtUtil.getUsernameFromToken(refreshToken);
        
        if (userId == null || StrUtil.isBlank(username)) {
            throw new BusinessException("Refresh Token 无效");
        }
        
        // 检查 Redis 中的 Refresh Token 是否匹配
        String storedRefreshToken = redisTemplate.opsForValue().get(USER_REFRESH_TOKEN_PREFIX + userId);
        if (!refreshToken.equals(storedRefreshToken)) {
            throw new BusinessException("Refresh Token 已失效");
        }
        
        // 查询用户
        User user = userMapper.selectById(userId);
        if (user == null || user.getStatus() == 0) {
            throw new BusinessException("用户不存在或已被禁用");
        }
        
        // 生成新的 Access Token 和 Refresh Token
        String newAccessToken = jwtUtil.generateAccessToken(userId, username, user.getRole());
        String newRefreshToken = jwtUtil.generateRefreshToken(userId, username);
        
        long accessExpireTime = jwtUtil.getAccessTokenExpiration();
        long refreshExpireTime = jwtUtil.getRefreshTokenExpiration();
        
        redisTemplate.opsForValue().set(USER_TOKEN_PREFIX + userId, newAccessToken, accessExpireTime, TimeUnit.MILLISECONDS);
        redisTemplate.opsForValue().set(USER_REFRESH_TOKEN_PREFIX + userId, newRefreshToken, refreshExpireTime, TimeUnit.MILLISECONDS);
        
        LoginVO loginVO = new LoginVO();
        loginVO.setUserId(user.getId());
        loginVO.setUsername(user.getUsername());
        loginVO.setNickname(user.getNickname());
        loginVO.setAvatar(user.getAvatar());
        loginVO.setRole(user.getRole());
        loginVO.setAccessToken(newAccessToken);
        loginVO.setRefreshToken(newRefreshToken);
        loginVO.setExpiresIn(accessExpireTime / 1000);
        
        return loginVO;
    }

    @Override
    public void logout(Long userId) {
        // 删除 Redis 中的 Token
        redisTemplate.delete(USER_TOKEN_PREFIX + userId);
        redisTemplate.delete(USER_REFRESH_TOKEN_PREFIX + userId);
        
        // 可以将 Token 加入黑名单 (可选)
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        UserVO userVO = new UserVO();
        userVO.setId(user.getId());
        userVO.setUsername(user.getUsername());
        userVO.setNickname(user.getNickname());
        userVO.setAvatar(user.getAvatar());
        userVO.setEmail(user.getEmail());
        userVO.setGender(user.getGender());
        userVO.setBio(user.getBio());
        userVO.setPostCount(user.getPostCount());
        userVO.setLikeCount(user.getLikeCount());
        userVO.setCreateTime(user.getCreateTime());
        
        return userVO;
    }

    @Override
    public User getUserByUsername(String username) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        return userMapper.selectOne(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUserInfo(Long userId, User user) {
        User existUser = userMapper.selectById(userId);
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 只允许更新部分字段
        user.setId(userId);
        user.setUsername(null); // 不允许修改用户名
        user.setPassword(null); // 不允许直接修改密码
        user.setRole(null); // 不允许修改角色
        user.setStatus(null); // 不允许修改状态
        
        int result = userMapper.updateById(user);
        
        // 发送用户信息更新消息到 MQ (用于更新缓存、ES 等)
        if (result > 0) {
            rabbitTemplate.convertAndSend("forum.user.update", userId);
        }
        
        return result > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 验证旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        
        // 更新密码
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setPassword(passwordEncoder.encode(newPassword));
        
        int result = userMapper.updateById(updateUser);
        
        // 使 Token 失效 (强制重新登录)
        if (result > 0) {
            redisTemplate.delete(USER_TOKEN_PREFIX + userId);
            redisTemplate.delete(USER_REFRESH_TOKEN_PREFIX + userId);
        }
        
        return result > 0;
    }

    @Override
    public Page<UserVO> getUserPage(Integer pageNum, Integer pageSize, String keyword) {
        Page<User> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(keyword)) {
            queryWrapper.and(wrapper -> 
                wrapper.like(User::getUsername, keyword)
                       .or()
                       .like(User::getNickname, keyword)
                       .or()
                       .like(User::getEmail, keyword)
            );
        }
        queryWrapper.orderByDesc(User::getCreateTime);
        
        Page<User> userPage = userMapper.selectPage(page, queryWrapper);
        
        Page<UserVO> voPage = new Page<>();
        voPage.setCurrent(userPage.getCurrent());
        voPage.setSize(userPage.getSize());
        voPage.setTotal(userPage.getTotal());
        voPage.setRecords(userPage.getRecords().stream().map(user -> {
            UserVO vo = new UserVO();
            vo.setId(user.getId());
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
            vo.setAvatar(user.getAvatar());
            vo.setEmail(user.getEmail());
            vo.setStatus(user.getStatus());
            vo.setRole(user.getRole());
            vo.setCreateTime(user.getCreateTime());
            return vo;
        }).toList());
        
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean toggleUserStatus(Long userId, Integer status) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setStatus(status);
        
        int result = userMapper.updateById(updateUser);
        
        // 如果禁用用户，使 Token 失效
        if (result > 0 && status == 0) {
            redisTemplate.delete(USER_TOKEN_PREFIX + userId);
            redisTemplate.delete(USER_REFRESH_TOKEN_PREFIX + userId);
        }
        
        return result > 0;
    }
}

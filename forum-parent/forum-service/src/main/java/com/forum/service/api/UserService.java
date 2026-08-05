package com.forum.service.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.forum.model.dto.LoginDTO;
import com.forum.model.dto.RegisterDTO;
import com.forum.model.entity.User;
import com.forum.model.vo.LoginVO;
import com.forum.model.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    Boolean register(RegisterDTO registerDTO);

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO loginDTO, String ip);

    /**
     * 刷新 Token
     */
    LoginVO refreshToken(String refreshToken);

    /**
     * 退出登录
     */
    void logout(Long userId);

    /**
     * 根据 ID 获取用户
     */
    UserVO getUserById(Long id);

    /**
     * 根据用户名获取用户
     */
    User getUserByUsername(String username);

    /**
     * 更新用户信息
     */
    Boolean updateUserInfo(Long userId, User user);

    /**
     * 修改密码
     */
    Boolean changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 分页查询用户列表 (管理员)
     */
    Page<UserVO> getUserPage(Integer pageNum, Integer pageSize, String keyword);

    /**
     * 禁用/启用用户
     */
    Boolean toggleUserStatus(Long userId, Integer status);
}

package com.forum.service.impl.category;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.forum.common.exception.BusinessException;
import com.forum.common.result.ResultCode;
import com.forum.dao.mapper.CategoryMapper;
import com.forum.dao.mapper.PostMapper;
import com.forum.model.entity.Category;
import com.forum.service.api.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 分类服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final PostMapper postMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCategory(Category category) {
        // 检查分类名称是否已存在
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getName, category.getName());
        Category existing = categoryMapper.selectOne(wrapper);
        if (existing != null) {
            throw new BusinessException("分类名称已存在");
        }
        
        categoryMapper.insert(category);
        log.info("创建分类成功，id={}", category.getId());
        return category.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateCategory(Category category) {
        if (category.getId() == null) {
            throw new BusinessException(ResultCode.PARAM_VALIDATION_ERROR, "分类 ID 不能为空");
        }
        
        Category existing = categoryMapper.selectById(category.getId());
        if (existing == null) {
            throw new BusinessException("分类不存在");
        }
        
        // 如果修改了名称，检查新名称是否已被使用
        if (!existing.getName().equals(category.getName())) {
            LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Category::getName, category.getName());
            wrapper.ne(Category::getId, category.getId());
            if (categoryMapper.selectOne(wrapper) != null) {
                throw new BusinessException("分类名称已存在");
            }
        }
        
        categoryMapper.updateById(category);
        log.info("更新分类成功，id={}", category.getId());
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteCategory(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_VALIDATION_ERROR, "分类 ID 不能为空");
        }
        
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        // 检查分类下是否有帖子
        long count = postMapper.selectCount(new LambdaQueryWrapper<>());
        if (count > 0) {
            throw new BusinessException("该分类下存在帖子，无法删除");
        }
        
        categoryMapper.deleteById(id);
        log.info("删除分类成功，id={}", id);
        return true;
    }

    @Override
    public Category getCategoryById(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_VALIDATION_ERROR, "分类 ID 不能为空");
        }
        
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        
        return category;
    }

    @Override
    public List<Category> getAllCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSort);
        return categoryMapper.selectList(wrapper);
    }

    @Override
    public Page<Category> getCategoryPage(Integer pageNum, Integer pageSize, String keyword) {
        Page<Category> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Category::getName, keyword);
        }
        wrapper.orderByAsc(Category::getSort);
        
        return categoryMapper.selectPage(page, wrapper);
    }

    @Override
    public List<Category> getCategoriesWithPostCount() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSort));
    }
}

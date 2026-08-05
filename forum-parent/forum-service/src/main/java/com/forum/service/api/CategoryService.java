package com.forum.service.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.forum.model.entity.Category;

import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService {

    /**
     * 创建分类
     */
    Long createCategory(Category category);

    /**
     * 更新分类
     */
    Boolean updateCategory(Category category);

    /**
     * 删除分类
     */
    Boolean deleteCategory(Long id);

    /**
     * 根据 ID 获取分类
     */
    Category getCategoryById(Long id);

    /**
     * 获取所有分类列表
     */
    List<Category> getAllCategories();

    /**
     * 分页查询分类列表
     */
    Page<Category> getCategoryPage(Integer pageNum, Integer pageSize, String keyword);

    /**
     * 获取分类及其帖子数量
     */
    List<Category> getCategoriesWithPostCount();
}

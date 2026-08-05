package com.forum.api.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.forum.common.result.Result;
import com.forum.model.entity.Category;
import com.forum.model.vo.CategoryVO;
import com.forum.service.api.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 分类管理控制器
 */
@Tag(name = "分类管理")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @Operation(summary = "创建分类")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Long> createCategory(@RequestBody Category category) {
        Long id = categoryService.createCategory(category);
        return Result.success(id);
    }

    @PutMapping
    @Operation(summary = "更新分类")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> updateCategory(@RequestBody Category category) {
        return Result.success(categoryService.updateCategory(category));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Boolean> deleteCategory(@PathVariable Long id) {
        return Result.success(categoryService.deleteCategory(id));
    }

    @GetMapping("/{id}")
    @Operation(summary = "根据 ID 获取分类")
    public Result<Category> getCategoryById(@PathVariable Long id) {
        return Result.success(categoryService.getCategoryById(id));
    }

    @GetMapping("/list")
    @Operation(summary = "获取所有分类列表")
    public Result<List<CategoryVO>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        List<CategoryVO> voList = categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return Result.success(voList);
    }

    @GetMapping("/page")
    @Operation(summary = "分页查询分类")
    public Result<Page<CategoryVO>> getCategoryPage(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword) {
        Page<Category> page = categoryService.getCategoryPage(pageNum, pageSize, keyword);
        
        Page<CategoryVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(page.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        
        return Result.success(voPage);
    }

    @GetMapping("/with-post-count")
    @Operation(summary = "获取分类及其帖子数量")
    public Result<List<CategoryVO>> getCategoriesWithPostCount() {
        List<Category> categories = categoryService.getCategoriesWithPostCount();
        List<CategoryVO> voList = categories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return Result.success(voList);
    }

    /**
     * 转换为 VO
     */
    private CategoryVO convertToVO(Category category) {
        CategoryVO vo = new CategoryVO();
        vo.setId(category.getId());
        vo.setName(category.getName());
        vo.setDescription(category.getDescription());
        vo.setIcon(category.getIcon());
        vo.setSort(category.getSort());
        vo.setPostCount(category.getPostCount());
        vo.setStatus(category.getStatus());
        vo.setCreateTime(category.getCreateTime());
        vo.setUpdateTime(category.getUpdateTime());
        return vo;
    }
}

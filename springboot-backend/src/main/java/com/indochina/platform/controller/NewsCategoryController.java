package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.indochina.platform.common.ApiResponse;
import com.indochina.platform.entity.NewsCategory;
import com.indochina.platform.service.NewsCategoryService;
import com.indochina.platform.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 新闻分类管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/news-category")
@Tag(name = "新闻分类管理", description = "新闻分类管理相关接口")
public class NewsCategoryController {

    @Autowired
    private NewsCategoryService newsCategoryService;

    /**
     * 分页查询新闻分类列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询新闻分类列表", description = "支持按名称、编码、状态等条件查询")
    public ApiResponse<IPage<NewsCategory>> getCategoryPage(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "分类名称") @RequestParam(required = false) String name,
            @Parameter(description = "分类编码") @RequestParam(required = false) String code,
            @Parameter(description = "状态(0:禁用,1:启用)") @RequestParam(required = false) Integer status,
            @Parameter(description = "父分类ID") @RequestParam(required = false) Long parentId) {
        
        try {
            IPage<NewsCategory> result = newsCategoryService.getCategoryPage(current, size, name, status, parentId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询新闻分类列表失败", e);
            return ApiResponse.error("查询分类列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取所有启用的分类
     */
    @GetMapping("/enabled")
    @Operation(summary = "获取所有启用的分类", description = "获取状态为启用的所有分类")
    public ApiResponse<List<NewsCategory>> getEnabledCategories() {
        try {
            List<NewsCategory> result = newsCategoryService.getEnabledCategories();
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取启用分类失败", e);
            return ApiResponse.error("获取启用分类失败：" + e.getMessage());
        }
    }

    /**
     * 获取顶级分类
     */
    @GetMapping("/top-level")
    @Operation(summary = "获取顶级分类", description = "获取没有父分类的顶级分类")
    public ApiResponse<List<NewsCategory>> getTopLevelCategories() {
        try {
            List<NewsCategory> result = newsCategoryService.getTopLevelCategories();
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取顶级分类失败", e);
            return ApiResponse.error("获取顶级分类失败：" + e.getMessage());
        }
    }

    /**
     * 获取子分类
     */
    @GetMapping("/{parentId}/children")
    @Operation(summary = "获取子分类", description = "获取指定父分类下的子分类")
    public ApiResponse<List<NewsCategory>> getChildCategories(
            @Parameter(description = "父分类ID") @PathVariable Long parentId) {
        
        try {
            List<NewsCategory> result = newsCategoryService.getChildCategories(parentId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取子分类失败", e);
            return ApiResponse.error("获取子分类失败：" + e.getMessage());
        }
    }

    /**
     * 获取分类树形结构
     */
    @GetMapping("/tree")
    @Operation(summary = "获取分类树形结构", description = "获取完整的分类树形结构")
    public ApiResponse<List<Map<String, Object>>> getCategoryTree() {
        try {
            List<Map<String, Object>> result = newsCategoryService.getCategoryTree();
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取分类树形结构失败", e);
            return ApiResponse.error("获取分类树形结构失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID获取分类详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取分类详情", description = "根据ID获取分类详情")
    public ApiResponse<NewsCategory> getCategoryById(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        
        try {
            NewsCategory category = newsCategoryService.getById(id);
            
            if (category == null) {
                return ApiResponse.error("分类不存在");
            }
            
            return ApiResponse.success(category);
        } catch (Exception e) {
            log.error("获取分类详情失败", e);
            return ApiResponse.error("获取分类详情失败：" + e.getMessage());
        }
    }

    /**
     * 根据编码获取分类
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "根据编码获取分类", description = "根据分类编码获取分类信息")
    public ApiResponse<NewsCategory> getCategoryByCode(
            @Parameter(description = "分类编码") @PathVariable String code) {
        
        try {
            NewsCategory category = newsCategoryService.getCategoryByCode(code);
            
            if (category == null) {
                return ApiResponse.error("分类不存在");
            }
            
            return ApiResponse.success(category);
        } catch (Exception e) {
            log.error("根据编码获取分类失败", e);
            return ApiResponse.error("获取分类失败：" + e.getMessage());
        }
    }

    /**
     * 创建分类
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "创建分类", description = "创建新的新闻分类")
    public ApiResponse<String> createCategory(@Valid @RequestBody NewsCategory category) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsCategoryService.createCategory(category, currentUserId);
            
            if (success) {
                return ApiResponse.success("分类创建成功");
            } else {
                return ApiResponse.error("分类创建失败");
            }
        } catch (Exception e) {
            log.error("创建分类失败", e);
            return ApiResponse.error("创建分类失败：" + e.getMessage());
        }
    }

    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "更新分类", description = "更新指定ID的分类")
    public ApiResponse<String> updateCategory(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @Valid @RequestBody NewsCategory category) {
        
        try {
            category.setId(id);
            Long currentUserId = getCurrentUserId();
            boolean success = newsCategoryService.updateCategory(category, currentUserId);
            
            if (success) {
                return ApiResponse.success("分类更新成功");
            } else {
                return ApiResponse.error("分类更新失败");
            }
        } catch (Exception e) {
            log.error("更新分类失败", e);
            return ApiResponse.error("更新分类失败：" + e.getMessage());
        }
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "删除分类", description = "删除指定ID的分类")
    public ApiResponse<String> deleteCategory(@Parameter(description = "分类ID") @PathVariable Long id) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsCategoryService.deleteCategory(id, currentUserId);
            
            if (success) {
                return ApiResponse.success("分类删除成功");
            } else {
                return ApiResponse.error("分类删除失败");
            }
        } catch (Exception e) {
            log.error("删除分类失败", e);
            return ApiResponse.error("删除分类失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除分类
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "批量删除分类", description = "批量删除指定ID的分类")
    public ApiResponse<String> batchDeleteCategories(@RequestBody List<Long> ids) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsCategoryService.batchDeleteCategory(ids, currentUserId);
            
            if (success) {
                return ApiResponse.success("批量删除成功");
            } else {
                return ApiResponse.error("批量删除失败");
            }
        } catch (Exception e) {
            log.error("批量删除分类失败", e);
            return ApiResponse.error("批量删除失败：" + e.getMessage());
        }
    }

    /**
     * 更新分类状态
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "更新分类状态", description = "启用或禁用分类")
    public ApiResponse<String> updateCategoryStatus(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @Parameter(description = "状态(0:禁用,1:启用)") @RequestParam Integer status) {
        
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsCategoryService.updateCategoryStatus(id, status, currentUserId);
            
            if (success) {
                return ApiResponse.success("状态更新成功");
            } else {
                return ApiResponse.error("状态更新失败");
            }
        } catch (Exception e) {
            log.error("更新分类状态失败", e);
            return ApiResponse.error("状态更新失败：" + e.getMessage());
        }
    }

    /**
     * 调整分类排序
     */
    @PutMapping("/{id}/sort")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "调整分类排序", description = "调整分类的排序顺序")
    public ApiResponse<String> updateCategorySort(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @Parameter(description = "排序值") @RequestParam Integer sortOrder) {
        
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsCategoryService.updateSortOrder(id, sortOrder, currentUserId);
            
            if (success) {
                return ApiResponse.success("排序调整成功");
            } else {
                return ApiResponse.error("排序调整失败");
            }
        } catch (Exception e) {
            log.error("调整分类排序失败", e);
            return ApiResponse.error("排序调整失败：" + e.getMessage());
        }
    }

    /**
     * 移动分类
     */
    @PutMapping("/{id}/move")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "移动分类", description = "将分类移动到新的父分类下")
    public ApiResponse<String> moveCategory(
            @Parameter(description = "分类ID") @PathVariable Long id,
            @Parameter(description = "新父分类ID，null表示移动到顶级") @RequestParam(required = false) Long newParentId) {
        
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsCategoryService.moveCategory(id, newParentId, currentUserId);
            
            if (success) {
                return ApiResponse.success("分类移动成功");
            } else {
                return ApiResponse.error("分类移动失败");
            }
        } catch (Exception e) {
            log.error("移动分类失败", e);
            return ApiResponse.error("分类移动失败：" + e.getMessage());
        }
    }

    /**
     * 获取分类统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取分类统计信息", description = "获取分类数量、新闻数量等统计信息")
    public ApiResponse<Map<String, Object>> getCategoryStatistics() {
        try {
            Map<String, Object> result = newsCategoryService.getCategoryStatistics();
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取分类统计信息失败", e);
            return ApiResponse.error("获取统计信息失败：" + e.getMessage());
        }
    }

    /**
     * 检查分类编码是否存在
     */
    @GetMapping("/check-code")
    @Operation(summary = "检查分类编码是否存在", description = "检查分类编码是否已被使用")
    public ApiResponse<Boolean> checkCategoryCodeExists(
            @Parameter(description = "分类编码") @RequestParam String code,
            @Parameter(description = "排除的分类ID") @RequestParam(required = false) Long excludeId) {
        
        try {
            boolean exists = newsCategoryService.isCodeExists(code, excludeId);
            return ApiResponse.success(exists);
        } catch (Exception e) {
            log.error("检查分类编码失败", e);
            return ApiResponse.error("检查编码失败：" + e.getMessage());
        }
    }

    /**
     * 检查分类名称是否存在
     */
    @GetMapping("/check-name")
    @Operation(summary = "检查分类名称是否存在", description = "检查分类名称是否已被使用")
    public ApiResponse<Boolean> checkCategoryNameExists(
            @Parameter(description = "分类名称") @RequestParam String name,
            @Parameter(description = "排除的分类ID") @RequestParam(required = false) Long excludeId) {
        
        try {
            boolean exists = newsCategoryService.isNameExists(name, excludeId);
            return ApiResponse.success(exists);
        } catch (Exception e) {
            log.error("检查分类名称失败", e);
            return ApiResponse.error("检查名称失败：" + e.getMessage());
        }
    }

    /**
     * 导出分类数据
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "导出分类数据", description = "导出分类数据到Excel")
    public ApiResponse<List<NewsCategory>> exportCategories(
            @Parameter(description = "分类名称") @RequestParam(required = false) String name,
            @Parameter(description = "分类编码") @RequestParam(required = false) String code,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "父分类ID") @RequestParam(required = false) Long parentId) {
        
        try {
            List<NewsCategory> result = newsCategoryService.exportCategories(name, status, parentId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("导出分类数据失败", e);
            return ApiResponse.error("导出数据失败：" + e.getMessage());
        }
    }

    /**
     * 导入分类数据
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "导入分类数据", description = "从Excel导入分类数据")
    public ApiResponse<Map<String, Object>> importCategories(@RequestBody List<NewsCategory> categories) {
        try {
            Long currentUserId = getCurrentUserId();
            Map<String, Object> result = newsCategoryService.importCategories(categories, currentUserId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("导入分类数据失败", e);
            return ApiResponse.error("导入数据失败：" + e.getMessage());
        }
    }

    /**
     * 获取当前用户ID
     * 从认证上下文获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        return SecurityUtils.getCurrentUserId();
    }
}
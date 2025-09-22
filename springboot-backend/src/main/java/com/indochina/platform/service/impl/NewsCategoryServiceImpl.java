package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.NewsCategory;
import com.indochina.platform.mapper.NewsCategoryMapper;
import com.indochina.platform.service.NewsCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 新闻分类服务实现类
 */
@Slf4j
@Service
public class NewsCategoryServiceImpl extends BaseServiceImpl<NewsCategoryMapper, NewsCategory> implements NewsCategoryService {

    @Autowired
    private NewsCategoryMapper categoryMapper;

    @Override
    public IPage<NewsCategory> getCategoryPage(Long current, Long size, String name, 
                                              Integer status, Long parentId) {
        Page<NewsCategory> page = new Page<>(current, size);
        return categoryMapper.selectCategoryPage(page, name, status, parentId);
    }

    @Override
    public NewsCategory getCategoryById(Long id) {
        if (id == null) {
            return null;
        }
        
        NewsCategory category = getById(id);
        if (category == null || category.getIsDeleted() == 1) {
            return null;
        }
        
        return category;
    }

    @Override
    @Transactional
    public boolean createCategory(NewsCategory category, Long currentUserId) {
        if (category == null || currentUserId == null) {
            return false;
        }
        
        // 检查编码和名称是否重复
        if (isCodeExists(category.getCode(), null)) {
            throw new RuntimeException("分类编码已存在");
        }
        if (isNameExists(category.getName(), null)) {
            throw new RuntimeException("分类名称已存在");
        }
        
        // 设置创建信息
        category.setCreateBy(currentUserId);
        category.setUpdateBy(currentUserId);
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());
        
        // 设置默认值
        if (category.getStatus() == null) {
            category.setStatus(NewsCategory.Status.ENABLED.getCode());
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        
        return save(category);
    }

    @Override
    @Transactional
    public boolean updateCategory(NewsCategory category, Long currentUserId) {
        if (category == null || category.getId() == null || currentUserId == null) {
            return false;
        }
        
        // 检查分类是否存在
        NewsCategory existingCategory = getById(category.getId());
        if (existingCategory == null) {
            return false;
        }
        
        // 检查编码和名称是否重复（排除自己）
        if (isCodeExists(category.getCode(), category.getId())) {
            throw new RuntimeException("分类编码已存在");
        }
        if (isNameExists(category.getName(), category.getId())) {
            throw new RuntimeException("分类名称已存在");
        }
        
        // 检查父分类循环引用
        if (category.getParentId() != null && category.getParentId() != 0) {
            if (isCircularReference(category.getId(), category.getParentId())) {
                throw new RuntimeException("不能设置自己或子分类为父分类");
            }
        }
        
        // 设置更新信息
        category.setUpdateBy(currentUserId);
        category.setUpdateTime(LocalDateTime.now());
        
        return updateById(category);
    }

    @Override
    @Transactional
    public boolean deleteCategory(Long id, Long currentUserId) {
        if (id == null || currentUserId == null) {
            return false;
        }
        
        // 检查是否可以删除
        if (!canDeleteCategory(id)) {
            throw new RuntimeException("该分类下存在子分类或新闻，无法删除");
        }
        
        // 软删除
        NewsCategory category = getById(id);
        if (category == null) {
            return false;
        }
        
        category.setIsDeleted(1);
        category.setUpdateBy(currentUserId);
        category.setUpdateTime(LocalDateTime.now());
        
        return updateById(category);
    }

    @Override
    @Transactional
    public boolean batchDeleteCategory(List<Long> ids, Long currentUserId) {
        if (ids == null || ids.isEmpty() || currentUserId == null) {
            return false;
        }
        
        // 检查每个分类是否可以删除
        for (Long id : ids) {
            if (!canDeleteCategory(id)) {
                throw new RuntimeException("存在分类下有子分类或新闻，无法批量删除");
            }
        }
        
        // 批量软删除
        QueryWrapper<NewsCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", ids).eq("is_deleted", 0);
        
        List<NewsCategory> categories = list(queryWrapper);
        if (categories.isEmpty()) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        for (NewsCategory category : categories) {
            category.setIsDeleted(1);
            category.setUpdateBy(currentUserId);
            category.setUpdateTime(now);
        }
        
        return updateBatchById(categories);
    }

    @Override
    public List<NewsCategory> getEnabledCategories() {
        return categoryMapper.selectEnabledCategories();
    }

    @Override
    public List<NewsCategory> getTopLevelCategories() {
        return categoryMapper.selectTopLevelCategories();
    }

    @Override
    public List<NewsCategory> getChildCategories(Long parentId) {
        if (parentId == null) {
            return new ArrayList<>();
        }
        return categoryMapper.selectChildCategories(parentId);
    }

    @Override
    public NewsCategory getCategoryByCode(String code) {
        if (!StringUtils.hasText(code)) {
            return null;
        }
        return categoryMapper.selectByCode(code);
    }

    @Override
    public boolean isCodeExists(String code, Long excludeId) {
        if (!StringUtils.hasText(code)) {
            return false;
        }
        return categoryMapper.countByCode(code, excludeId) > 0;
    }

    @Override
    public boolean isNameExists(String name, Long excludeId) {
        if (!StringUtils.hasText(name)) {
            return false;
        }
        return categoryMapper.countByName(name, excludeId) > 0;
    }

    @Override
    public boolean canDeleteCategory(Long id) {
        if (id == null) {
            return false;
        }
        
        // 检查是否有子分类
        int childCount = categoryMapper.countChildCategories(id);
        if (childCount > 0) {
            return false;
        }
        
        // 检查是否有新闻
        NewsCategory category = getById(id);
        if (category != null) {
            int newsCount = categoryMapper.countNewsByCategory(category.getCode());
            if (newsCount > 0) {
                return false;
            }
        }
        
        return true;
    }

    @Override
    public List<Map<String, Object>> getCategoryTree() {
        List<NewsCategory> categories = categoryMapper.selectCategoryTree();
        return buildCategoryTree(categories, 0L);
    }

    @Override
    public List<Map<String, Object>> buildCategoryTree(List<NewsCategory> categories, Long parentId) {
        if (categories == null || categories.isEmpty()) {
            return new ArrayList<>();
        }
        
        return categories.stream()
                .filter(category -> Objects.equals(category.getParentId(), parentId))
                .map(category -> {
                    Map<String, Object> node = new HashMap<>();
                    node.put("id", category.getId());
                    node.put("name", category.getName());
                    node.put("code", category.getCode());
                    node.put("description", category.getDescription());
                    node.put("status", category.getStatus());
                    node.put("sortOrder", category.getSortOrder());
                    node.put("parentId", category.getParentId());
                    node.put("createTime", category.getCreateTime());
                    
                    // 递归获取子分类
                    List<Map<String, Object>> children = buildCategoryTree(categories, category.getId());
                    if (!children.isEmpty()) {
                        node.put("children", children);
                    }
                    
                    return node;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean updateCategoryStatus(Long id, Integer status, Long currentUserId) {
        if (id == null || status == null || currentUserId == null) {
            return false;
        }
        
        NewsCategory category = getById(id);
        if (category == null) {
            return false;
        }
        
        category.setStatus(status);
        category.setUpdateBy(currentUserId);
        category.setUpdateTime(LocalDateTime.now());
        
        return updateById(category);
    }

    @Override
    @Transactional
    public boolean batchUpdateStatus(List<Long> ids, Integer status, Long currentUserId) {
        if (ids == null || ids.isEmpty() || status == null || currentUserId == null) {
            return false;
        }
        
        QueryWrapper<NewsCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", ids).eq("is_deleted", 0);
        
        List<NewsCategory> categories = list(queryWrapper);
        if (categories.isEmpty()) {
            return false;
        }
        
        LocalDateTime now = LocalDateTime.now();
        for (NewsCategory category : categories) {
            category.setStatus(status);
            category.setUpdateBy(currentUserId);
            category.setUpdateTime(now);
        }
        
        return updateBatchById(categories);
    }

    @Override
    @Transactional
    public boolean updateSortOrder(Long id, Integer sortOrder, Long currentUserId) {
        if (id == null || sortOrder == null || currentUserId == null) {
            return false;
        }
        
        NewsCategory category = getById(id);
        if (category == null) {
            return false;
        }
        
        category.setSortOrder(sortOrder);
        category.setUpdateBy(currentUserId);
        category.setUpdateTime(LocalDateTime.now());
        
        return updateById(category);
    }

    @Override
    @Transactional
    public boolean moveCategory(Long id, Long parentId, Long currentUserId) {
        if (id == null || currentUserId == null) {
            return false;
        }
        
        // 检查循环引用
        if (parentId != null && parentId != 0) {
            if (isCircularReference(id, parentId)) {
                throw new RuntimeException("不能设置自己或子分类为父分类");
            }
        }
        
        NewsCategory category = getById(id);
        if (category == null) {
            return false;
        }
        
        category.setParentId(parentId == null ? 0L : parentId);
        category.setUpdateBy(currentUserId);
        category.setUpdateTime(LocalDateTime.now());
        
        return updateById(category);
    }

    @Override
    @Transactional
    public Map<String, Object> importCategories(List<NewsCategory> categories, Long currentUserId) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> errorMessages = new ArrayList<>();
        
        if (categories == null || categories.isEmpty()) {
            result.put("success", false);
            result.put("message", "导入数据为空");
            return result;
        }
        
        for (NewsCategory category : categories) {
            try {
                if (createCategory(category, currentUserId)) {
                    successCount++;
                } else {
                    failCount++;
                    errorMessages.add("分类《" + category.getName() + "》导入失败");
                }
            } catch (Exception e) {
                failCount++;
                errorMessages.add("分类《" + category.getName() + "》导入异常：" + e.getMessage());
                log.error("导入分类失败", e);
            }
        }
        
        result.put("success", failCount == 0);
        result.put("successCount", successCount);
        result.put("failCount", failCount);
        result.put("errorMessages", errorMessages);
        result.put("message", String.format("导入完成，成功%d条，失败%d条", successCount, failCount));
        
        return result;
    }

    @Override
    public List<NewsCategory> exportCategories(String name, Integer status, Long parentId) {
        QueryWrapper<NewsCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0);
        
        if (StringUtils.hasText(name)) {
            queryWrapper.like("name", name);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        if (parentId != null) {
            queryWrapper.eq("parent_id", parentId);
        }
        
        queryWrapper.orderByAsc("sort_order").orderByDesc("create_time");
        
        return list(queryWrapper);
    }

    @Override
    public Map<String, Object> getCategoryStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 总分类数
        QueryWrapper<NewsCategory> totalWrapper = new QueryWrapper<>();
        totalWrapper.eq("is_deleted", 0);
        long totalCount = count(totalWrapper);
        statistics.put("totalCount", totalCount);
        
        // 启用分类数
        QueryWrapper<NewsCategory> enabledWrapper = new QueryWrapper<>();
        enabledWrapper.eq("is_deleted", 0).eq("status", NewsCategory.Status.ENABLED.getCode());
        long enabledCount = count(enabledWrapper);
        statistics.put("enabledCount", enabledCount);
        
        // 禁用分类数
        QueryWrapper<NewsCategory> disabledWrapper = new QueryWrapper<>();
        disabledWrapper.eq("is_deleted", 0).eq("status", NewsCategory.Status.DISABLED.getCode());
        long disabledCount = count(disabledWrapper);
        statistics.put("disabledCount", disabledCount);
        
        // 顶级分类数
        QueryWrapper<NewsCategory> topLevelWrapper = new QueryWrapper<>();
        topLevelWrapper.eq("is_deleted", 0)
                      .and(wrapper -> wrapper.isNull("parent_id").or().eq("parent_id", 0));
        long topLevelCount = count(topLevelWrapper);
        statistics.put("topLevelCount", topLevelCount);
        
        return statistics;
    }

    /**
     * 检查循环引用
     * @param categoryId 分类ID
     * @param parentId 父分类ID
     * @return 是否存在循环引用
     */
    private boolean isCircularReference(Long categoryId, Long parentId) {
        if (categoryId == null || parentId == null || parentId == 0) {
            return false;
        }
        
        // 如果父分类就是自己，直接返回true
        if (Objects.equals(categoryId, parentId)) {
            return true;
        }
        
        // 递归检查父分类链
        Set<Long> visited = new HashSet<>();
        Long currentParentId = parentId;
        
        while (currentParentId != null && currentParentId != 0) {
            if (visited.contains(currentParentId)) {
                // 检测到循环
                return true;
            }
            
            if (Objects.equals(categoryId, currentParentId)) {
                return true;
            }
            
            visited.add(currentParentId);
            
            NewsCategory parentCategory = getById(currentParentId);
            if (parentCategory == null) {
                break;
            }
            
            currentParentId = parentCategory.getParentId();
        }
        
        return false;
    }
}
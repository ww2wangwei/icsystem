package com.indochina.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.indochina.platform.entity.NewsCategory;

import java.util.List;
import java.util.Map;

/**
 * 新闻分类服务接口
 */
public interface NewsCategoryService extends BaseService<NewsCategory> {

    /**
     * 分页查询新闻分类列表
     * @param current 当前页
     * @param size 每页大小
     * @param name 分类名称关键字
     * @param status 状态
     * @param parentId 父分类ID
     * @return 分页结果
     */
    IPage<NewsCategory> getCategoryPage(Long current, Long size, String name, 
                                       Integer status, Long parentId);

    /**
     * 根据ID获取分类详情
     * @param id 分类ID
     * @return 分类详情
     */
    NewsCategory getCategoryById(Long id);

    /**
     * 创建新闻分类
     * @param category 分类信息
     * @param currentUserId 当前用户ID
     * @return 创建结果
     */
    boolean createCategory(NewsCategory category, Long currentUserId);

    /**
     * 更新新闻分类
     * @param category 分类信息
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateCategory(NewsCategory category, Long currentUserId);

    /**
     * 删除新闻分类
     * @param id 分类ID
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean deleteCategory(Long id, Long currentUserId);

    /**
     * 批量删除新闻分类
     * @param ids 分类ID列表
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean batchDeleteCategory(List<Long> ids, Long currentUserId);

    /**
     * 获取所有启用的分类（用于下拉选择）
     * @return 启用的分类列表
     */
    List<NewsCategory> getEnabledCategories();

    /**
     * 获取顶级分类
     * @return 顶级分类列表
     */
    List<NewsCategory> getTopLevelCategories();

    /**
     * 获取子分类
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<NewsCategory> getChildCategories(Long parentId);

    /**
     * 根据编码获取分类
     * @param code 分类编码
     * @return 分类信息
     */
    NewsCategory getCategoryByCode(String code);

    /**
     * 检查分类编码是否存在
     * @param code 分类编码
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean isCodeExists(String code, Long excludeId);

    /**
     * 检查分类名称是否存在
     * @param name 分类名称
     * @param excludeId 排除的ID
     * @return 是否存在
     */
    boolean isNameExists(String name, Long excludeId);

    /**
     * 检查是否可以删除分类（没有子分类和新闻）
     * @param id 分类ID
     * @return 是否可以删除
     */
    boolean canDeleteCategory(Long id);

    /**
     * 获取分类树形结构
     * @return 分类树列表
     */
    List<Map<String, Object>> getCategoryTree();

    /**
     * 构建分类树形结构（递归）
     * @param categories 分类列表
     * @param parentId 父分类ID
     * @return 树形结构
     */
    List<Map<String, Object>> buildCategoryTree(List<NewsCategory> categories, Long parentId);

    /**
     * 启用/禁用分类
     * @param id 分类ID
     * @param status 状态
     * @param currentUserId 当前用户ID
     * @return 操作结果
     */
    boolean updateCategoryStatus(Long id, Integer status, Long currentUserId);

    /**
     * 批量更新分类状态
     * @param ids 分类ID列表
     * @param status 状态
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean batchUpdateStatus(List<Long> ids, Integer status, Long currentUserId);

    /**
     * 调整分类排序
     * @param id 分类ID
     * @param sortOrder 排序值
     * @param currentUserId 当前用户ID
     * @return 调整结果
     */
    boolean updateSortOrder(Long id, Integer sortOrder, Long currentUserId);

    /**
     * 移动分类到指定父分类下
     * @param id 分类ID
     * @param parentId 新父分类ID
     * @param currentUserId 当前用户ID
     * @return 移动结果
     */
    boolean moveCategory(Long id, Long parentId, Long currentUserId);

    /**
     * 导入分类数据
     * @param categories 分类列表
     * @param currentUserId 当前用户ID
     * @return 导入结果
     */
    Map<String, Object> importCategories(List<NewsCategory> categories, Long currentUserId);

    /**
     * 导出分类数据
     * @param name 分类名称关键字
     * @param status 状态
     * @param parentId 父分类ID
     * @return 分类列表
     */
    List<NewsCategory> exportCategories(String name, Integer status, Long parentId);

    /**
     * 获取分类统计信息
     * @return 统计信息
     */
    Map<String, Object> getCategoryStatistics();
}
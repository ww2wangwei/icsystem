package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.NewsCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 新闻分类数据访问层接口
 */
@Mapper
public interface NewsCategoryMapper extends BaseMapper<NewsCategory> {

    /**
     * 分页查询新闻分类列表
     * @param page 分页对象
     * @param name 分类名称关键字
     * @param status 状态
     * @param parentId 父分类ID
     * @return 分页结果
     */
    @Select("<script>" +
            "SELECT * FROM news_category WHERE is_deleted = 0" +
            "<if test='name != null and name != &quot;&quot;'>" +
            " AND name LIKE CONCAT('%', #{name}, '%')" +
            "</if>" +
            "<if test='status != null'>" +
            " AND status = #{status}" +
            "</if>" +
            "<if test='parentId != null'>" +
            " AND parent_id = #{parentId}" +
            "</if>" +
            " ORDER BY sort_order ASC, create_time DESC" +
            "</script>")
    IPage<NewsCategory> selectCategoryPage(Page<NewsCategory> page,
                                          @Param("name") String name,
                                          @Param("status") Integer status,
                                          @Param("parentId") Long parentId);

    /**
     * 查询所有启用的分类（用于下拉选择）
     * @return 启用的分类列表
     */
    @Select("SELECT * FROM news_category WHERE is_deleted = 0 AND status = 1 " +
            "ORDER BY sort_order ASC, create_time DESC")
    List<NewsCategory> selectEnabledCategories();

    /**
     * 查询顶级分类
     * @return 顶级分类列表
     */
    @Select("SELECT * FROM news_category WHERE is_deleted = 0 AND status = 1 " +
            "AND (parent_id IS NULL OR parent_id = 0) " +
            "ORDER BY sort_order ASC, create_time DESC")
    List<NewsCategory> selectTopLevelCategories();

    /**
     * 查询子分类
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    @Select("SELECT * FROM news_category WHERE is_deleted = 0 AND status = 1 " +
            "AND parent_id = #{parentId} " +
            "ORDER BY sort_order ASC, create_time DESC")
    List<NewsCategory> selectChildCategories(@Param("parentId") Long parentId);

    /**
     * 根据编码查询分类
     * @param code 分类编码
     * @return 分类信息
     */
    @Select("SELECT * FROM news_category WHERE is_deleted = 0 AND code = #{code}")
    NewsCategory selectByCode(@Param("code") String code);

    /**
     * 检查分类编码是否存在（排除指定ID）
     * @param code 分类编码
     * @param excludeId 排除的ID
     * @return 存在数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM news_category WHERE is_deleted = 0 AND code = #{code}" +
            "<if test='excludeId != null'>" +
            " AND id != #{excludeId}" +
            "</if>" +
            "</script>")
    int countByCode(@Param("code") String code, @Param("excludeId") Long excludeId);

    /**
     * 检查分类名称是否存在（排除指定ID）
     * @param name 分类名称
     * @param excludeId 排除的ID
     * @return 存在数量
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM news_category WHERE is_deleted = 0 AND name = #{name}" +
            "<if test='excludeId != null'>" +
            " AND id != #{excludeId}" +
            "</if>" +
            "</script>")
    int countByName(@Param("name") String name, @Param("excludeId") Long excludeId);

    /**
     * 检查是否有子分类
     * @param parentId 父分类ID
     * @return 子分类数量
     */
    @Select("SELECT COUNT(*) FROM news_category WHERE is_deleted = 0 AND parent_id = #{parentId}")
    int countChildCategories(@Param("parentId") Long parentId);

    /**
     * 检查分类下是否有新闻
     * @param categoryCode 分类编码
     * @return 新闻数量
     */
    @Select("SELECT COUNT(*) FROM news WHERE is_deleted = 0 AND category = #{categoryCode}")
    int countNewsByCategory(@Param("categoryCode") String categoryCode);

    /**
     * 获取分类树形结构
     * @return 分类树列表
     */
    @Select("SELECT * FROM news_category WHERE is_deleted = 0 AND status = 1 " +
            "ORDER BY COALESCE(parent_id, 0), sort_order ASC, create_time DESC")
    List<NewsCategory> selectCategoryTree();
}
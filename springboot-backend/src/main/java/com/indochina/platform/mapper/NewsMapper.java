package com.indochina.platform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.News;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 新闻数据访问层接口
 */
@Mapper
public interface NewsMapper extends BaseMapper<News> {

    /**
     * 分页查询新闻列表（带权限控制）
     * @param page 分页对象
     * @param title 标题关键字
     * @param category 分类
     * @param status 状态
     * @param timeRange 时间范围
     * @param ownerOnly 是否只查询自己创建的
     * @param currentUserId 当前用户ID
     * @return 分页结果
     */
    @Select("<script>" +
            "SELECT * FROM news WHERE is_deleted = 0" +
            "<if test='title != null and title != &quot;&quot;'>" +
            " AND title LIKE CONCAT('%', #{title}, '%')" +
            "</if>" +
            "<if test='category != null and category != &quot;&quot;'>" +
            " AND category = #{category}" +
            "</if>" +
            "<if test='status != null'>" +
            " AND status = #{status}" +
            "</if>" +
            "<if test='timeRange != null and timeRange != &quot;&quot;'>" +
            " AND (" +
            "   (#{timeRange} = 'today' AND DATE(create_time) = CURDATE()) OR" +
            "   (#{timeRange} = 'week' AND create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)) OR" +
            "   (#{timeRange} = 'month' AND create_time >= DATE_SUB(NOW(), INTERVAL 1 MONTH)) OR" +
            "   (#{timeRange} = 'quarter' AND create_time >= DATE_SUB(NOW(), INTERVAL 3 MONTH)) OR" +
            "   (#{timeRange} = 'year' AND create_time >= DATE_SUB(NOW(), INTERVAL 1 YEAR))" +
            " )" +
            "</if>" +
            "<if test='ownerOnly == true'>" +
            " AND create_by = #{currentUserId}" +
            "</if>" +
            " ORDER BY is_highlight DESC, sort_order ASC, publish_time DESC, create_time DESC" +
            "</script>")
    IPage<News> selectNewsPage(Page<News> page,
                              @Param("title") String title,
                              @Param("category") String category,
                              @Param("status") Integer status,
                              @Param("timeRange") String timeRange,
                              @Param("ownerOnly") Boolean ownerOnly,
                              @Param("currentUserId") Long currentUserId);

    /**
     * 查询热门新闻（按浏览量排序）
     * @param limit 限制数量
     * @return 热门新闻列表
     */
    @Select("SELECT * FROM news WHERE is_deleted = 0 AND status = 1 " +
            "ORDER BY view_count DESC, publish_time DESC LIMIT #{limit}")
    List<News> selectHotNews(@Param("limit") Integer limit);

    /**
     * 查询最新新闻
     * @param limit 限制数量
     * @return 最新新闻列表
     */
    @Select("SELECT * FROM news WHERE is_deleted = 0 AND status = 1 " +
            "ORDER BY publish_time DESC, create_time DESC LIMIT #{limit}")
    List<News> selectLatestNews(@Param("limit") Integer limit);

    /**
     * 查询高亮新闻
     * @param limit 限制数量
     * @return 高亮新闻列表
     */
    @Select("SELECT * FROM news WHERE is_deleted = 0 AND status = 1 AND is_highlight = 1 " +
            "ORDER BY sort_order ASC, publish_time DESC LIMIT #{limit}")
    List<News> selectHighlightNews(@Param("limit") Integer limit);

    /**
     * 获取滚动新闻（按sort_order排序的前4条新闻）
     * @param limit 限制数量
     * @return 滚动新闻列表
     */
    @Select("SELECT * FROM news WHERE is_deleted = 0 AND status = 1 " +
            "ORDER BY sort_order ASC, publish_time DESC LIMIT #{limit}")
    List<News> selectCarouselNews(@Param("limit") Integer limit);

    /**
     * 根据分类查询新闻
     * @param page 分页对象
     * @param category 分类
     * @return 分页结果
     */
    @Select("SELECT * FROM news WHERE is_deleted = 0 AND status = 1 AND category = #{category} " +
            "ORDER BY is_highlight DESC, sort_order ASC, publish_time DESC")
    IPage<News> selectNewsByCategory(Page<News> page, @Param("category") String category);

    /**
     * 增加浏览次数
     * @param id 新闻ID
     * @return 影响行数
     */
    @Update("UPDATE news SET view_count = view_count + 1 WHERE id = #{id} AND is_deleted = 0")
    int incrementViewCount(@Param("id") Long id);

    /**
     * 获取新闻统计信息
     * @param currentUserId 当前用户ID（用于权限控制）
     * @return 统计信息
     */
    @Select("<script>" +
            "SELECT " +
            "COUNT(*) as totalCount, " +
            "COUNT(CASE WHEN status = 0 THEN 1 END) as draftCount, " +
            "COUNT(CASE WHEN status = 1 THEN 1 END) as publishedCount, " +
            "COUNT(CASE WHEN status = 2 THEN 1 END) as offlineCount, " +
            "COALESCE(SUM(view_count), 0) as totalViewCount " +
            "FROM news WHERE is_deleted = 0" +
            "<if test='currentUserId != null'>" +
            " AND create_by = #{currentUserId}" +
            "</if>" +
            "</script>")
    Map<String, Object> getNewsStatistics(@Param("currentUserId") Long currentUserId);

    /**
     * 获取分类统计信息
     * @return 分类统计列表
     */
    @Select("SELECT category, COUNT(*) as count FROM news " +
            "WHERE is_deleted = 0 AND status = 1 " +
            "GROUP BY category ORDER BY count DESC")
    List<Map<String, Object>> getCategoryStatistics();

    /**
     * 搜索新闻（全文搜索）
     * @param page 分页对象
     * @param keyword 关键字
     * @return 分页结果
     */
    @Select("SELECT * FROM news WHERE is_deleted = 0 AND status = 1 " +
            "AND (title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR summary LIKE CONCAT('%', #{keyword}, '%') " +
            "OR content LIKE CONCAT('%', #{keyword}, '%') " +
            "OR author LIKE CONCAT('%', #{keyword}, '%')) " +
            "ORDER BY " +
            "CASE WHEN title LIKE CONCAT('%', #{keyword}, '%') THEN 1 " +
            "WHEN summary LIKE CONCAT('%', #{keyword}, '%') THEN 2 " +
            "ELSE 3 END, " +
            "publish_time DESC")
    IPage<News> searchNews(Page<News> page, @Param("keyword") String keyword);

    /**
     * 获取相关新闻推荐
     * @param category 分类
     * @param excludeId 排除的新闻ID
     * @param limit 限制数量
     * @return 相关新闻列表
     */
    @Select("SELECT * FROM news WHERE is_deleted = 0 AND status = 1 " +
            "AND category = #{category} AND id != #{excludeId} " +
            "ORDER BY publish_time DESC LIMIT #{limit}")
    List<News> getRelatedNews(@Param("category") String category,
                             @Param("excludeId") Long excludeId,
                             @Param("limit") Integer limit);
}
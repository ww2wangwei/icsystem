package com.indochina.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.indochina.platform.entity.News;

import java.util.List;
import java.util.Map;

/**
 * 新闻服务接口
 */
public interface NewsService extends BaseService<News> {

    /**
     * 分页查询新闻列表
     * @param current 当前页
     * @param size 每页大小
     * @param title 标题关键字
     * @param category 分类
     * @param status 状态
     * @param timeRange 时间范围
     * @param ownerOnly 是否只查询自己创建的
     * @param currentUserId 当前用户ID
     * @return 分页结果
     */
    IPage<News> getNewsPage(Long current, Long size, String title, String category, 
                           Integer status, String timeRange, Boolean ownerOnly, Long currentUserId);

    /**
     * 根据ID获取新闻详情（包含权限检查）
     * @param id 新闻ID
     * @param currentUserId 当前用户ID
     * @param incrementView 是否增加浏览次数
     * @return 新闻详情
     */
    News getNewsById(Long id, Long currentUserId, Boolean incrementView);

    /**
     * 创建新闻
     * @param news 新闻信息
     * @param currentUserId 当前用户ID
     * @return 创建结果
     */
    boolean createNews(News news, Long currentUserId);

    /**
     * 更新新闻
     * @param news 新闻信息
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateNews(News news, Long currentUserId);

    /**
     * 删除新闻
     * @param id 新闻ID
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean deleteNews(Long id, Long currentUserId);

    /**
     * 批量删除新闻
     * @param ids 新闻ID列表
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean batchDeleteNews(List<Long> ids, Long currentUserId);

    /**
     * 发布新闻
     * @param id 新闻ID
     * @param currentUserId 当前用户ID
     * @return 发布结果
     */
    boolean publishNews(Long id, Long currentUserId);

    /**
     * 下线新闻
     * @param id 新闻ID
     * @param currentUserId 当前用户ID
     * @return 下线结果
     */
    boolean offlineNews(Long id, Long currentUserId);

    /**
     * 设置新闻高亮
     * @param id 新闻ID
     * @param isHighlight 是否高亮
     * @param currentUserId 当前用户ID
     * @return 设置结果
     */
    boolean setNewsHighlight(Long id, Boolean isHighlight, Long currentUserId);

    /**
     * 获取热门新闻
     * @param limit 限制数量
     * @return 热门新闻列表
     */
    List<News> getHotNews(Integer limit);

    /**
     * 获取最新新闻
     * @param limit 限制数量
     * @return 最新新闻列表
     */
    List<News> getLatestNews(Integer limit);

    /**
     * 获取高亮新闻
     * @param limit 限制数量
     * @return 高亮新闻列表
     */
    List<News> getHighlightNews(Integer limit);

    /**
     * 获取滚动新闻（按sort_order排序的前4条新闻）
     * @param limit 限制数量
     * @return 滚动新闻列表
     */
    List<News> getCarouselNews(Integer limit);

    /**
     * 根据分类获取新闻
     * @param current 当前页
     * @param size 每页大小
     * @param category 分类
     * @return 分页结果
     */
    IPage<News> getNewsByCategory(Long current, Long size, String category);

    /**
     * 搜索新闻
     * @param current 当前页
     * @param size 每页大小
     * @param keyword 关键字
     * @return 分页结果
     */
    IPage<News> searchNews(Long current, Long size, String keyword);

    /**
     * 获取相关新闻推荐
     * @param category 分类
     * @param excludeId 排除的新闻ID
     * @param limit 限制数量
     * @return 相关新闻列表
     */
    List<News> getRelatedNews(String category, Long excludeId, Integer limit);

    /**
     * 获取新闻统计信息
     * @param currentUserId 当前用户ID（用于权限控制）
     * @return 统计信息
     */
    Map<String, Object> getNewsStatistics(Long currentUserId);

    /**
     * 获取分类统计信息
     * @return 分类统计列表
     */
    List<Map<String, Object>> getCategoryStatistics();

    /**
     * 增加浏览次数
     * @param id 新闻ID
     * @return 增加结果
     */
    boolean incrementViewCount(Long id);

    /**
     * 批量更新新闻状态
     * @param ids 新闻ID列表
     * @param status 状态
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean batchUpdateStatus(List<Long> ids, Integer status, Long currentUserId);

    /**
     * 批量设置高亮
     * @param ids 新闻ID列表
     * @param isHighlight 是否高亮
     * @param currentUserId 当前用户ID
     * @return 设置结果
     */
    boolean batchSetHighlight(List<Long> ids, Boolean isHighlight, Long currentUserId);

    /**
     * 导入新闻数据
     * @param newsList 新闻列表
     * @param currentUserId 当前用户ID
     * @return 导入结果
     */
    Map<String, Object> importNews(List<News> newsList, Long currentUserId);

    /**
     * 导出新闻数据
     * @param title 标题关键字
     * @param category 分类
     * @param status 状态
     * @param ownerOnly 是否只导出自己创建的
     * @param currentUserId 当前用户ID
     * @return 新闻列表
     */
    List<News> exportNews(String title, String category, Integer status, 
                         Boolean ownerOnly, Long currentUserId);
}
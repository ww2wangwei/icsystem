package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.News;
import com.indochina.platform.mapper.NewsMapper;
import com.indochina.platform.service.NewsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 新闻服务实现类
 */
@Slf4j
@Service
public class NewsServiceImpl extends BaseServiceImpl<NewsMapper, News> implements NewsService {

    @Autowired
    private NewsMapper newsMapper;

    @Override
    public IPage<News> getNewsPage(Long current, Long size, String title, String category, 
                                  Integer status, String timeRange, Boolean ownerOnly, Long currentUserId) {
        Page<News> page = new Page<>(current, size);
        return newsMapper.selectNewsPage(page, title, category, status, timeRange, ownerOnly, currentUserId);
    }

    @Override
    public News getNewsById(Long id, Long currentUserId, Boolean incrementView) {
        if (id == null) {
            return null;
        }
        
        News news = getById(id);
        if (news == null || news.getIsDeleted() == 1) {
            return null;
        }
        
        // 权限检查：只有创建者或管理员可以查看未发布的新闻
        if (!news.isPublished() && currentUserId != null && 
            !Objects.equals(news.getCreateBy(), currentUserId)) {
            // 这里可以添加管理员权限检查
            return null;
        }
        
        // 增加浏览次数（仅对已发布的新闻）
        if (Boolean.TRUE.equals(incrementView) && news.isPublished()) {
            incrementViewCount(id);
            news.incrementViewCount();
        }
        
        return news;
    }

    @Override
    @Transactional
    public boolean createNews(News news, Long currentUserId) {
        if (news == null || currentUserId == null) {
            return false;
        }
        
        // 设置创建信息
        news.setCreateBy(currentUserId);
        news.setUpdateBy(currentUserId);
        news.setCreateTime(LocalDateTime.now());
        news.setUpdateTime(LocalDateTime.now());
        
        // 设置默认值
        if (news.getStatus() == null) {
            news.setStatus(News.Status.DRAFT.getCode());
        }
        if (news.getViewCount() == null) {
            news.setViewCount(0);
        }
        if (news.getIsHighlight() == null) {
            news.setIsHighlight(0);
        }
        if (news.getSortOrder() == null) {
            news.setSortOrder(0);
        }
        
        // 如果是发布状态，设置发布时间
        if (News.Status.PUBLISHED.getCode().equals(news.getStatus()) && news.getPublishTime() == null) {
            news.setPublishTime(LocalDateTime.now());
        }
        
        return save(news);
    }

    @Override
    @Transactional
    public boolean updateNews(News news, Long currentUserId) {
        if (news == null || news.getId() == null || currentUserId == null) {
            return false;
        }
        
        // 检查权限：只有创建者可以修改
        News existingNews = getById(news.getId());
        if (existingNews == null || !Objects.equals(existingNews.getCreateBy(), currentUserId)) {
            return false;
        }
        
        // 设置更新信息
        news.setUpdateBy(currentUserId);
        news.setUpdateTime(LocalDateTime.now());
        
        // 如果状态改为发布且之前没有发布时间，设置发布时间
        if (News.Status.PUBLISHED.getCode().equals(news.getStatus()) && 
            existingNews.getPublishTime() == null) {
            news.setPublishTime(LocalDateTime.now());
        }
        
        return updateById(news);
    }

    @Override
    @Transactional
    public boolean deleteNews(Long id, Long currentUserId) {
        if (id == null || currentUserId == null) {
            return false;
        }
        
        // 检查权限：只有创建者可以删除
        News news = getById(id);
        if (news == null || !Objects.equals(news.getCreateBy(), currentUserId)) {
            return false;
        }
        
        // 软删除
        news.setIsDeleted(1);
        news.setUpdateBy(currentUserId);
        news.setUpdateTime(LocalDateTime.now());
        
        return updateById(news);
    }

    @Override
    @Transactional
    public boolean batchDeleteNews(List<Long> ids, Long currentUserId) {
        if (ids == null || ids.isEmpty() || currentUserId == null) {
            return false;
        }
        
        // 检查权限：只能删除自己创建的新闻
        QueryWrapper<News> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", ids)
                   .eq("create_by", currentUserId)
                   .eq("is_deleted", 0);
        
        List<News> newsList = list(queryWrapper);
        if (newsList.isEmpty()) {
            return false;
        }
        
        // 批量软删除
        for (News news : newsList) {
            news.setIsDeleted(1);
            news.setUpdateBy(currentUserId);
            news.setUpdateTime(LocalDateTime.now());
        }
        
        return updateBatchById(newsList);
    }

    @Override
    @Transactional
    public boolean publishNews(Long id, Long currentUserId) {
        return updateNewsStatus(id, News.Status.PUBLISHED.getCode(), currentUserId);
    }

    @Override
    @Transactional
    public boolean offlineNews(Long id, Long currentUserId) {
        return updateNewsStatus(id, News.Status.OFFLINE.getCode(), currentUserId);
    }

    @Override
    @Transactional
    public boolean setNewsHighlight(Long id, Boolean isHighlight, Long currentUserId) {
        if (id == null || currentUserId == null) {
            return false;
        }
        
        News news = getById(id);
        if (news == null || !Objects.equals(news.getCreateBy(), currentUserId)) {
            return false;
        }
        
        news.setIsHighlight(Boolean.TRUE.equals(isHighlight) ? 1 : 0);
        news.setUpdateBy(currentUserId);
        news.setUpdateTime(LocalDateTime.now());
        
        return updateById(news);
    }

    @Override
    public List<News> getHotNews(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        return newsMapper.selectHotNews(limit);
    }

    @Override
    public List<News> getLatestNews(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        return newsMapper.selectLatestNews(limit);
    }

    @Override
    public List<News> getHighlightNews(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 5;
        }
        return newsMapper.selectHighlightNews(limit);
    }

    @Override
    public List<News> getCarouselNews(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 4;
        }
        return newsMapper.selectCarouselNews(limit);
    }

    @Override
    public IPage<News> getNewsByCategory(Long current, Long size, String category) {
        Page<News> page = new Page<>(current, size);
        return newsMapper.selectNewsByCategory(page, category);
    }

    @Override
    public IPage<News> searchNews(Long current, Long size, String keyword) {
        Page<News> page = new Page<>(current, size);
        return newsMapper.searchNews(page, keyword);
    }

    @Override
    public List<News> getRelatedNews(String category, Long excludeId, Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 5;
        }
        return newsMapper.getRelatedNews(category, excludeId, limit);
    }

    @Override
    public Map<String, Object> getNewsStatistics(Long currentUserId) {
        return newsMapper.getNewsStatistics(currentUserId);
    }

    @Override
    public List<Map<String, Object>> getCategoryStatistics() {
        return newsMapper.getCategoryStatistics();
    }

    @Override
    @Transactional
    public boolean incrementViewCount(Long id) {
        if (id == null) {
            return false;
        }
        return newsMapper.incrementViewCount(id) > 0;
    }

    @Override
    @Transactional
    public boolean batchUpdateStatus(List<Long> ids, Integer status, Long currentUserId) {
        if (ids == null || ids.isEmpty() || status == null || currentUserId == null) {
            return false;
        }
        
        // 检查权限：只能修改自己创建的新闻
        QueryWrapper<News> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", ids)
                   .eq("create_by", currentUserId)
                   .eq("is_deleted", 0);
        
        List<News> newsList = list(queryWrapper);
        if (newsList.isEmpty()) {
            return false;
        }
        
        // 批量更新状态
        LocalDateTime now = LocalDateTime.now();
        for (News news : newsList) {
            news.setStatus(status);
            news.setUpdateBy(currentUserId);
            news.setUpdateTime(now);
            
            // 如果是发布状态且之前没有发布时间，设置发布时间
            if (News.Status.PUBLISHED.getCode().equals(status) && news.getPublishTime() == null) {
                news.setPublishTime(now);
            }
        }
        
        return updateBatchById(newsList);
    }

    @Override
    @Transactional
    public boolean batchSetHighlight(List<Long> ids, Boolean isHighlight, Long currentUserId) {
        if (ids == null || ids.isEmpty() || currentUserId == null) {
            return false;
        }
        
        // 检查权限：只能修改自己创建的新闻
        QueryWrapper<News> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", ids)
                   .eq("create_by", currentUserId)
                   .eq("is_deleted", 0);
        
        List<News> newsList = list(queryWrapper);
        if (newsList.isEmpty()) {
            return false;
        }
        
        // 批量设置高亮
        LocalDateTime now = LocalDateTime.now();
        for (News news : newsList) {
            news.setIsHighlight(Boolean.TRUE.equals(isHighlight) ? 1 : 0);
            news.setUpdateBy(currentUserId);
            news.setUpdateTime(now);
        }
        
        return updateBatchById(newsList);
    }

    @Override
    @Transactional
    public Map<String, Object> importNews(List<News> newsList, Long currentUserId) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        List<String> errorMessages = new ArrayList<>();
        
        if (newsList == null || newsList.isEmpty()) {
            result.put("success", false);
            result.put("message", "导入数据为空");
            return result;
        }
        
        for (News news : newsList) {
            try {
                if (createNews(news, currentUserId)) {
                    successCount++;
                } else {
                    failCount++;
                    errorMessages.add("新闻《" + news.getTitle() + "》导入失败");
                }
            } catch (Exception e) {
                failCount++;
                errorMessages.add("新闻《" + news.getTitle() + "》导入异常：" + e.getMessage());
                log.error("导入新闻失败", e);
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
    public List<News> exportNews(String title, String category, Integer status, 
                                Boolean ownerOnly, Long currentUserId) {
        QueryWrapper<News> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_deleted", 0);
        
        if (StringUtils.hasText(title)) {
            queryWrapper.like("title", title);
        }
        if (StringUtils.hasText(category)) {
            queryWrapper.eq("category", category);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        if (Boolean.TRUE.equals(ownerOnly) && currentUserId != null) {
            queryWrapper.eq("create_by", currentUserId);
        }
        
        queryWrapper.orderByDesc("is_highlight")
                   .orderByAsc("sort_order")
                   .orderByDesc("publish_time")
                   .orderByDesc("create_time");
        
        return list(queryWrapper);
    }

    /**
     * 更新新闻状态的通用方法
     */
    private boolean updateNewsStatus(Long id, Integer status, Long currentUserId) {
        if (id == null || status == null || currentUserId == null) {
            return false;
        }
        
        News news = getById(id);
        if (news == null || !Objects.equals(news.getCreateBy(), currentUserId)) {
            return false;
        }
        
        news.setStatus(status);
        news.setUpdateBy(currentUserId);
        news.setUpdateTime(LocalDateTime.now());
        
        // 如果是发布状态且之前没有发布时间，设置发布时间
        if (News.Status.PUBLISHED.getCode().equals(status) && news.getPublishTime() == null) {
            news.setPublishTime(LocalDateTime.now());
        }
        
        return updateById(news);
    }
}
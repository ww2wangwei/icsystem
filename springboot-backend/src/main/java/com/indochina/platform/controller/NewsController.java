package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.indochina.platform.common.ApiResponse;
import com.indochina.platform.entity.News;
import com.indochina.platform.service.NewsService;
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
 * 新闻管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/news")
@Tag(name = "新闻管理", description = "新闻管理相关接口")
public class NewsController {

    @Autowired
    private NewsService newsService;

    /**
     * 分页查询新闻列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询新闻列表", description = "支持按标题、分类、状态、时间等条件查询")
    public ApiResponse<IPage<News>> getNewsPage(
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "标题关键字") @RequestParam(required = false) String title,
            @Parameter(description = "分类") @RequestParam(required = false) String category,
            @Parameter(description = "状态(0:草稿,1:已发布,2:已下线)") @RequestParam(required = false) Integer status,
            @Parameter(description = "时间范围(today:今天,week:最近一周,month:最近一月,quarter:最近三月,year:最近一年)") @RequestParam(required = false) String timeRange,
            @Parameter(description = "是否只查询自己创建的") @RequestParam(defaultValue = "false") Boolean ownerOnly) {
        
        try {
            // 这里应该从认证上下文获取当前用户ID，暂时使用固定值
            Long currentUserId = getCurrentUserId();
            
            IPage<News> result = newsService.getNewsPage(current, size, title, category, status, timeRange, ownerOnly, currentUserId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("查询新闻列表失败", e);
            return ApiResponse.error("查询新闻列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID获取新闻详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取新闻详情", description = "根据ID获取新闻详情，会增加浏览次数")
    public ApiResponse<News> getNewsById(
            @Parameter(description = "新闻ID") @PathVariable Long id,
            @Parameter(description = "是否增加浏览次数") @RequestParam(defaultValue = "true") Boolean incrementView) {
        
        try {
            Long currentUserId = getCurrentUserId();
            News news = newsService.getNewsById(id, currentUserId, incrementView);
            
            if (news == null) {
                return ApiResponse.error("新闻不存在或无权限访问");
            }
            
            return ApiResponse.success(news);
        } catch (Exception e) {
            log.error("获取新闻详情失败", e);
            return ApiResponse.error("获取新闻详情失败：" + e.getMessage());
        }
    }

    /**
     * 创建新闻
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "创建新闻", description = "创建新的新闻文章")
    public ApiResponse<String> createNews(@Valid @RequestBody News news) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsService.createNews(news, currentUserId);
            
            if (success) {
                return ApiResponse.success("新闻创建成功");
            } else {
                return ApiResponse.error("新闻创建失败");
            }
        } catch (Exception e) {
            log.error("创建新闻失败", e);
            return ApiResponse.error("创建新闻失败：" + e.getMessage());
        }
    }

    /**
     * 更新新闻
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "更新新闻", description = "更新指定ID的新闻")
    public ApiResponse<String> updateNews(
            @Parameter(description = "新闻ID") @PathVariable Long id,
            @Valid @RequestBody News news) {
        
        try {
            news.setId(id);
            Long currentUserId = getCurrentUserId();
            boolean success = newsService.updateNews(news, currentUserId);
            
            if (success) {
                return ApiResponse.success("新闻更新成功");
            } else {
                return ApiResponse.error("新闻更新失败或无权限");
            }
        } catch (Exception e) {
            log.error("更新新闻失败", e);
            return ApiResponse.error("更新新闻失败：" + e.getMessage());
        }
    }

    /**
     * 删除新闻
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "删除新闻", description = "根据ID删除新闻")
    public ApiResponse<String> deleteNews(@Parameter(description = "新闻ID") @PathVariable Long id) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsService.deleteNews(id, currentUserId);
            
            if (success) {
                return ApiResponse.success("新闻删除成功");
            } else {
                return ApiResponse.error("新闻删除失败或无权限");
            }
        } catch (Exception e) {
            log.error("删除新闻失败", e);
            return ApiResponse.error("删除新闻失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除新闻
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "批量删除新闻", description = "批量删除指定ID的新闻")
    public ApiResponse<String> batchDeleteNews(@RequestBody List<Long> ids) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsService.batchDeleteNews(ids, currentUserId);
            
            if (success) {
                return ApiResponse.success("批量删除成功");
            } else {
                return ApiResponse.error("批量删除失败或无权限");
            }
        } catch (Exception e) {
            log.error("批量删除新闻失败", e);
            return ApiResponse.error("批量删除失败：" + e.getMessage());
        }
    }

    /**
     * 发布新闻
     */
    @PutMapping("/{id}/publish")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "发布新闻", description = "将草稿状态的新闻发布")
    public ApiResponse<String> publishNews(@Parameter(description = "新闻ID") @PathVariable Long id) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsService.publishNews(id, currentUserId);
            
            if (success) {
                return ApiResponse.success("新闻发布成功");
            } else {
                return ApiResponse.error("新闻发布失败或无权限");
            }
        } catch (Exception e) {
            log.error("发布新闻失败", e);
            return ApiResponse.error("发布新闻失败：" + e.getMessage());
        }
    }

    /**
     * 下线新闻
     */
    @PutMapping("/{id}/offline")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "下线新闻", description = "将已发布的新闻下线")
    public ApiResponse<String> offlineNews(@Parameter(description = "新闻ID") @PathVariable Long id) {
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsService.offlineNews(id, currentUserId);
            
            if (success) {
                return ApiResponse.success("新闻下线成功");
            } else {
                return ApiResponse.error("新闻下线失败或无权限");
            }
        } catch (Exception e) {
            log.error("下线新闻失败", e);
            return ApiResponse.error("下线新闻失败：" + e.getMessage());
        }
    }

    /**
     * 设置新闻高亮
     */
    @PutMapping("/{id}/highlight")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "设置新闻高亮", description = "设置或取消新闻高亮显示")
    public ApiResponse<String> setNewsHighlight(
            @Parameter(description = "新闻ID") @PathVariable Long id,
            @Parameter(description = "是否高亮") @RequestParam Boolean isHighlight) {
        
        try {
            Long currentUserId = getCurrentUserId();
            boolean success = newsService.setNewsHighlight(id, isHighlight, currentUserId);
            
            if (success) {
                return ApiResponse.success(isHighlight ? "设置高亮成功" : "取消高亮成功");
            } else {
                return ApiResponse.error("操作失败或无权限");
            }
        } catch (Exception e) {
            log.error("设置新闻高亮失败", e);
            return ApiResponse.error("操作失败：" + e.getMessage());
        }
    }

    /**
     * 获取热门新闻
     */
    @GetMapping("/hot")
    @Operation(summary = "获取热门新闻", description = "按浏览量排序获取热门新闻")
    public ApiResponse<List<News>> getHotNews(
            @Parameter(description = "限制数量", example = "10") @RequestParam(defaultValue = "10") Integer limit) {
        
        try {
            List<News> result = newsService.getHotNews(limit);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取热门新闻失败", e);
            return ApiResponse.error("获取热门新闻失败：" + e.getMessage());
        }
    }

    /**
     * 获取最新新闻
     */
    @GetMapping("/latest")
    @Operation(summary = "获取最新新闻", description = "按发布时间排序获取最新新闻")
    public ApiResponse<List<News>> getLatestNews(
            @Parameter(description = "限制数量", example = "10") @RequestParam(defaultValue = "10") Integer limit) {
        
        try {
            List<News> result = newsService.getLatestNews(limit);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取最新新闻失败", e);
            return ApiResponse.error("获取最新新闻失败：" + e.getMessage());
        }
    }

    /**
     * 获取高亮新闻
     */
    @GetMapping("/highlight")
    @Operation(summary = "获取高亮新闻", description = "获取设置为高亮的新闻")
    public ApiResponse<List<News>> getHighlightNews(
            @Parameter(description = "限制数量", example = "5") @RequestParam(defaultValue = "5") Integer limit) {
        
        try {
            List<News> result = newsService.getHighlightNews(limit);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取高亮新闻失败", e);
            return ApiResponse.error("获取高亮新闻失败：" + e.getMessage());
        }
    }

    /**
     * 获取滚动新闻（首页轮播图）
     */
    @GetMapping("/carousel")
    @Operation(summary = "获取滚动新闻", description = "按sort_order排序获取首页滚动新闻")
    public ApiResponse<List<News>> getCarouselNews(
            @Parameter(description = "限制数量", example = "4") @RequestParam(defaultValue = "4") Integer limit) {
        
        try {
            List<News> result = newsService.getCarouselNews(limit);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取滚动新闻失败", e);
            return ApiResponse.error("获取滚动新闻失败：" + e.getMessage());
        }
    }

    /**
     * 根据分类获取新闻
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "根据分类获取新闻", description = "获取指定分类的新闻列表")
    public ApiResponse<IPage<News>> getNewsByCategory(
            @Parameter(description = "分类编码") @PathVariable String category,
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Long size) {
        
        try {
            IPage<News> result = newsService.getNewsByCategory(current, size, category);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("根据分类获取新闻失败", e);
            return ApiResponse.error("获取新闻失败：" + e.getMessage());
        }
    }

    /**
     * 搜索新闻
     */
    @GetMapping("/search")
    @Operation(summary = "搜索新闻", description = "根据关键字搜索新闻")
    public ApiResponse<IPage<News>> searchNews(
            @Parameter(description = "搜索关键字") @RequestParam String keyword,
            @Parameter(description = "当前页", example = "1") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Long size) {
        
        try {
            IPage<News> result = newsService.searchNews(current, size, keyword);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("搜索新闻失败", e);
            return ApiResponse.error("搜索新闻失败：" + e.getMessage());
        }
    }

    /**
     * 获取相关新闻推荐
     */
    @GetMapping("/{id}/related")
    @Operation(summary = "获取相关新闻推荐", description = "根据新闻分类推荐相关新闻")
    public ApiResponse<List<News>> getRelatedNews(
            @Parameter(description = "新闻ID") @PathVariable Long id,
            @Parameter(description = "限制数量", example = "5") @RequestParam(defaultValue = "5") Integer limit) {
        
        try {
            News news = newsService.getNewsById(id, getCurrentUserId(), false);
            if (news == null) {
                return ApiResponse.error("新闻不存在");
            }
            
            List<News> result = newsService.getRelatedNews(news.getCategory(), id, limit);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取相关新闻失败", e);
            return ApiResponse.error("获取相关新闻失败：" + e.getMessage());
        }
    }

    /**
     * 获取新闻统计信息
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取新闻统计信息", description = "获取新闻数量、浏览量等统计信息")
    public ApiResponse<Map<String, Object>> getNewsStatistics(
            @Parameter(description = "是否只统计自己的") @RequestParam(defaultValue = "false") Boolean ownerOnly) {
        
        try {
            Long currentUserId = ownerOnly ? getCurrentUserId() : null;
            Map<String, Object> result = newsService.getNewsStatistics(currentUserId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取新闻统计信息失败", e);
            return ApiResponse.error("获取统计信息失败：" + e.getMessage());
        }
    }

    /**
     * 获取分类统计信息
     */
    @GetMapping("/category-statistics")
    @Operation(summary = "获取分类统计信息", description = "获取各分类的新闻数量统计")
    public ApiResponse<List<Map<String, Object>>> getCategoryStatistics() {
        try {
            List<Map<String, Object>> result = newsService.getCategoryStatistics();
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("获取分类统计信息失败", e);
            return ApiResponse.error("获取分类统计信息失败：" + e.getMessage());
        }
    }

    /**
     * 批量更新新闻状态
     */
    @PutMapping("/batch/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "批量更新新闻状态", description = "批量更新指定新闻的状态")
    public ApiResponse<String> batchUpdateStatus(
            @RequestBody Map<String, Object> request) {
        
        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            Integer status = (Integer) request.get("status");
            
            Long currentUserId = getCurrentUserId();
            boolean success = newsService.batchUpdateStatus(ids, status, currentUserId);
            
            if (success) {
                return ApiResponse.success("批量更新状态成功");
            } else {
                return ApiResponse.error("批量更新状态失败或无权限");
            }
        } catch (Exception e) {
            log.error("批量更新新闻状态失败", e);
            return ApiResponse.error("批量更新状态失败：" + e.getMessage());
        }
    }

    /**
     * 批量设置高亮
     */
    @PutMapping("/batch/highlight")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "批量设置高亮", description = "批量设置或取消新闻高亮")
    public ApiResponse<String> batchSetHighlight(
            @RequestBody Map<String, Object> request) {
        
        try {
            @SuppressWarnings("unchecked")
            List<Long> ids = (List<Long>) request.get("ids");
            Boolean isHighlight = (Boolean) request.get("isHighlight");
            
            Long currentUserId = getCurrentUserId();
            boolean success = newsService.batchSetHighlight(ids, isHighlight, currentUserId);
            
            if (success) {
                return ApiResponse.success("批量设置高亮成功");
            } else {
                return ApiResponse.error("批量设置高亮失败或无权限");
            }
        } catch (Exception e) {
            log.error("批量设置新闻高亮失败", e);
            return ApiResponse.error("批量设置高亮失败：" + e.getMessage());
        }
    }

    /**
     * 导出新闻数据
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "导出新闻数据", description = "导出新闻数据到Excel")
    public ApiResponse<List<News>> exportNews(
            @Parameter(description = "标题关键字") @RequestParam(required = false) String title,
            @Parameter(description = "分类") @RequestParam(required = false) String category,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "是否只导出自己创建的") @RequestParam(defaultValue = "false") Boolean ownerOnly) {
        
        try {
            Long currentUserId = getCurrentUserId();
            List<News> result = newsService.exportNews(title, category, status, ownerOnly, currentUserId);
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("导出新闻数据失败", e);
            return ApiResponse.error("导出数据失败：" + e.getMessage());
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
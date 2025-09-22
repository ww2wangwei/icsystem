package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * 新闻实体类
 * 对应数据库表：news
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("news")
public class News extends BaseEntity {

    /**
     * 新闻标题
     */
    @NotBlank(message = "新闻标题不能为空")
    @Size(max = 200, message = "新闻标题长度不能超过200个字符")
    private String title;

    /**
     * 新闻摘要
     */
    @Size(max = 500, message = "新闻摘要长度不能超过500个字符")
    private String summary;

    /**
     * 新闻内容
     */
    private String content;

    /**
     * 新闻分类
     */
    @Size(max = 50, message = "新闻分类长度不能超过50个字符")
    private String category;

    /**
     * 封面图片URL
     */
    @Size(max = 500, message = "封面图片URL长度不能超过500个字符")
    private String coverImage;

    /**
     * 新闻来源
     */
    @Size(max = 100, message = "新闻来源长度不能超过100个字符")
    private String source;

    /**
     * 作者
     */
    @Size(max = 50, message = "作者长度不能超过50个字符")
    private String author;

    /**
     * 发布时间
     */
    private LocalDateTime publishTime;

    /**
     * 浏览次数
     */
    private Integer viewCount = 0;

    /**
     * 状态(0:草稿,1:已发布,2:已下线)
     */
    private Integer status = 0;

    /**
     * 是否高亮(0:否,1:是)
     */
    private Integer isHighlight = 0;

    /**
     * 排序顺序
     */
    private Integer sortOrder = 0;

    // 枚举常量定义

    /**
     * 新闻状态枚举
     */
    public enum Status {
        DRAFT(0, "草稿"),
        PUBLISHED(1, "已发布"),
        OFFLINE(2, "已下线");

        private final Integer code;
        private final String description;

        Status(Integer code, String description) {
            this.code = code;
            this.description = description;
        }

        public Integer getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 新闻分类枚举
     */
    public enum Category {
        ALLIANCE("alliance", "联盟动态"),
        COOPERATION("cooperation", "合作交流"),
        ACADEMIC("academic", "学术活动"),
        STUDENT("student", "学生活动"),
        POLICY("policy", "政策动态"),
        INDUSTRY("industry", "产业动态"),
        TRAINING("training", "技术培训"),
        IMPORTANT("important", "重要新闻");

        private final String code;
        private final String description;

        Category(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 获取状态描述
     */
    public String getStatusDescription() {
        if (status == null) {
            return null;
        }
        for (Status s : Status.values()) {
            if (s.getCode().equals(status)) {
                return s.getDescription();
            }
        }
        return status.toString();
    }

    /**
     * 获取分类描述
     */
    public String getCategoryDescription() {
        if (category == null) {
            return null;
        }
        for (Category c : Category.values()) {
            if (c.getCode().equals(category)) {
                return c.getDescription();
            }
        }
        return category;
    }

    /**
     * 是否已发布
     */
    public boolean isPublished() {
        return Status.PUBLISHED.getCode().equals(status);
    }

    /**
     * 是否为草稿
     */
    public boolean isDraft() {
        return Status.DRAFT.getCode().equals(status);
    }

    /**
     * 是否已下线
     */
    public boolean isOffline() {
        return Status.OFFLINE.getCode().equals(status);
    }

    /**
     * 是否高亮显示
     */
    public boolean isHighlighted() {
        return Integer.valueOf(1).equals(isHighlight);
    }

    /**
     * 增加浏览次数
     */
    public void incrementViewCount() {
        if (viewCount == null) {
            viewCount = 0;
        }
        viewCount++;
    }
}
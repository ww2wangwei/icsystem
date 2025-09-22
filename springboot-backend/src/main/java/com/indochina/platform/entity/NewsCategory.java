package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 新闻分类实体类
 * 对应数据库表：news_category
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("news_category")
public class NewsCategory extends BaseEntity {

    /**
     * 分类名称
     */
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称长度不能超过50个字符")
    private String name;

    /**
     * 分类编码
     */
    @NotBlank(message = "分类编码不能为空")
    @Size(max = 50, message = "分类编码长度不能超过50个字符")
    private String code;

    /**
     * 分类描述
     */
    @Size(max = 200, message = "分类描述长度不能超过200个字符")
    private String description;

    /**
     * 排序顺序
     */
    private Integer sortOrder = 0;

    /**
     * 状态(0:禁用,1:启用)
     */
    private Integer status = 1;

    /**
     * 父分类ID
     */
    private Long parentId;

    // 枚举常量定义

    /**
     * 分类状态枚举
     */
    public enum Status {
        DISABLED(0, "禁用"),
        ENABLED(1, "启用");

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
     * 是否启用
     */
    public boolean isEnabled() {
        return Status.ENABLED.getCode().equals(status);
    }

    /**
     * 是否禁用
     */
    public boolean isDisabled() {
        return Status.DISABLED.getCode().equals(status);
    }

    /**
     * 是否为顶级分类
     */
    public boolean isTopLevel() {
        return parentId == null || parentId == 0;
    }
}
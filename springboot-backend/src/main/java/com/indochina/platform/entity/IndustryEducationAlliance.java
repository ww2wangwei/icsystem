package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

/**
 * 产教联盟实体类
 * 对应数据库表：industry_education_alliance
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("industry_education_alliance")
public class IndustryEducationAlliance extends BaseEntity {

    /**
     * 联盟名称
     */
    @NotBlank(message = "联盟名称不能为空")
    @Size(max = 200, message = "联盟名称长度不能超过200个字符")
    private String name;

    /**
     * 英文名称
     */
    @Size(max = 200, message = "英文名称长度不能超过200个字符")
    private String englishName;

    /**
     * 联盟简介
     */
    private String description;

    /**
     * Logo图片URL
     */
    @Size(max = 500, message = "Logo URL长度不能超过500个字符")
    private String logoUrl;

    /**
     * 官网地址
     */
    @Size(max = 200, message = "官网地址长度不能超过200个字符")
    @Pattern(regexp = "^(https?://.+)?$", message = "官网地址格式不正确")
    private String website;

    /**
     * 联盟使命
     */
    private String mission;

    /**
     * 联盟愿景
     */
    private String vision;

    /**
     * 联盟状态
     * 枚举值：active(活跃), inactive(不活跃)
     */
    private String status;

    /**
     * 所属用户ID（联盟归属用户）
     * 用于实现数据归属控制
     */
    private Long ownerUserId;

    /**
     * 联系地址
     */
    @Size(max = 500, message = "联系地址长度不能超过500个字符")
    private String contactAddress;

    /**
     * 联系电话
     */
    @Size(max = 50, message = "联系电话长度不能超过50个字符")
    private String contactPhone;

    /**
     * 联系邮箱
     */
    @Email(message = "联系邮箱格式不正确")
    @Size(max = 100, message = "联系邮箱长度不能超过100个字符")
    private String contactEmail;

    /**
     * 成立日期
     */
    private java.time.LocalDate establishedDate;



    // 枚举常量定义

    /**
     * 联盟状态枚举
     */
    public enum Status {
        active("活跃"),
        inactive("非活跃");

        private final String description;

        Status(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
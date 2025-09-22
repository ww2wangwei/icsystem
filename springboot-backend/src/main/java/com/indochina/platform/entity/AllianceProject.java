package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

/**
 * 联盟项目实体类
 * 对应数据库表：alliance_project
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alliance_project")
public class AllianceProject extends BaseEntity {

    /**
     * 联盟ID
     */
    @NotNull(message = "联盟ID不能为空")
    private Long allianceId;

    /**
     * 项目名称
     */
    @NotBlank(message = "项目名称不能为空")
    @Size(max = 200, message = "项目名称长度不能超过200个字符")
    @TableField("name")
    private String projectName;

    /**
     * 项目编号
     */
    @Size(max = 50, message = "项目编号长度不能超过50个字符")
    private String projectCode;

    /**
     * 项目类型
     * 枚举值：research(科研项目), training(培训项目), cooperation(合作项目), exchange(交流项目), other(其他)
     */
    @NotBlank(message = "项目类型不能为空")
    private String projectType;

    /**
     * 项目状态
     * 枚举值：planning(规划中), in_progress(进行中), completed(已完成), suspended(已暂停), cancelled(已取消)
     */
    @TableField("status")
    private String projectStatus;

    /**
     * 项目优先级
     * 枚举值：low(低), medium(中), high(高), urgent(紧急)
     */
    private String priority;

    /**
     * 项目描述
     */
    private String description;

    /**
     * 项目目标
     */
    private String objectives;

    /**
     * 牵头单位
     */
    @Size(max = 200, message = "牵头单位长度不能超过200个字符")
    private String leadOrganization;

    /**
     * 参与单位
     */
    private String participatingOrganizations;

    /**
     * 项目预算
     */
    @DecimalMin(value = "0.0", message = "项目预算不能为负数")
    private BigDecimal budget;

    /**
     * 实际花费
     */
    @DecimalMin(value = "0.0", message = "实际花费不能为负数")
    private BigDecimal actualCost;

    /**
     * 开始时间
     */
    private java.time.LocalDate startDate;

    /**
     * 结束时间
     */
    private java.time.LocalDate endDate;

    /**
     * 项目进度（百分比）
     */
    private Integer progress;

    /**
     * 项目成果
     */
    private String achievements;

    /**
     * 附件URL
     */
    @Size(max = 500, message = "附件URL长度不能超过500个字符")
    private String attachmentUrl;

    /**
     * 联系人姓名
     */
    @Size(max = 50, message = "联系人姓名长度不能超过50个字符")
    private String contactName;

    /**
     * 联系电话
     */
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    @Pattern(regexp = "^[0-9+\\-\\s()]*$", message = "联系电话格式不正确")
    private String contactPhone;

    /**
     * 联系邮箱
     */
    @Size(max = 100, message = "联系邮箱长度不能超过100个字符")
    @Email(message = "联系邮箱格式不正确")
    private String contactEmail;

    /**
     * 所属用户ID（项目归属用户）
     * 用于实现数据归属控制
     */
    private Long ownerUserId;

    // 枚举常量定义

    /**
     * 项目类型枚举
     */
    public enum ProjectType {
        RESEARCH("research", "科研项目"),
        TRAINING("training", "培训项目"),
        COOPERATION("cooperation", "合作项目"),
        EXCHANGE("exchange", "交流项目"),
        OTHER("other", "其他");

        private final String code;
        private final String description;

        ProjectType(String code, String description) {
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
     * 项目状态枚举
     */
    public enum ProjectStatus {
        PLANNING("planning", "规划中"),
        IN_PROGRESS("in_progress", "进行中"),
        COMPLETED("completed", "已完成"),
        SUSPENDED("suspended", "已暂停"),
        CANCELLED("cancelled", "已取消");

        private final String code;
        private final String description;

        ProjectStatus(String code, String description) {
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
     * 项目优先级枚举
     */
    public enum Priority {
        LOW("low", "低"),
        MEDIUM("medium", "中"),
        HIGH("high", "高"),
        URGENT("urgent", "紧急");

        private final String code;
        private final String description;

        Priority(String code, String description) {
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
}
package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

/**
 * 企业实体类
 * 对应数据库表：company
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("company")
@Schema(description = "企业实体")
public class Company extends BaseEntity {

    /**
     * 企业名称
     */
    @NotBlank(message = "企业名称不能为空")
    @Size(max = 200, message = "企业名称长度不能超过200个字符")
    @Schema(description = "企业名称", example = "阿里巴巴集团")
    private String name;

    /**
     * 英文名称
     */
    @Size(max = 200, message = "英文名称长度不能超过200个字符")
    @Schema(description = "英文名称", example = "Alibaba Group")
    private String englishName;

    /**
     * 企业简介
     */
    @Schema(description = "企业简介", example = "全球领先的数字经济体")
    private String description;

    /**
     * Logo图片URL
     */
    @Size(max = 500, message = "Logo URL长度不能超过500个字符")
    @Schema(description = "Logo图片URL", example = "https://example.com/logo.png")
    private String logoUrl;

    /**
     * 官网地址
     */
    @Size(max = 200, message = "官网地址长度不能超过200个字符")
    @Pattern(regexp = "^(https?://.+)?$", message = "官网地址格式不正确")
    @Schema(description = "官网地址", example = "https://www.alibaba.com")
    private String website;

    /**
     * 企业性质
     * 枚举值：central-soe(央企), state-owned(国企), private-listed(民营上市企业), other(其他)
     */
    private String companyNature;

    /**
     * 行业类型
     * 枚举值：construction(建筑施工), technology(通信技术), manufacturing(制造业), 
     *        finance(金融服务), education(教育培训), healthcare(医疗健康), other(其他)
     */
    private String industryType;

    /**
     * 所在城市
     */
    @Size(max = 100, message = "所在城市长度不能超过100个字符")
    private String city;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 经营范围
     */
    private String businessScope;

    /**
     * 联系电话（敏感信息）
     */
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    @Pattern(regexp = "^[0-9+\\-\\s()]*$", message = "联系电话格式不正确")
    private String contactPhone;

    /**
     * 联系邮箱（敏感信息）
     */
    @Size(max = 100, message = "联系邮箱长度不能超过100个字符")
    @Email(message = "联系邮箱格式不正确")
    private String contactEmail;

    /**
     * 联系人姓名（敏感信息）
     */
    @Size(max = 50, message = "联系人姓名长度不能超过50个字符")
    private String contactName;

    /**
     * 联系人职位（敏感信息）
     */
    @Size(max = 100, message = "联系人职位长度不能超过100个字符")
    private String contactPosition;

    /**
     * 联系地址（敏感信息）
     */
    private String contactAddress;

    /**
     * 职位名称
     */
    private String jobTitles;

    /**
     * 薪资范围
     */
    private String jobSalaries;

    /**
     * 职位描述
     */
    @Schema(description = "职位描述", example = "负责软件开发、系统维护等工作")
    private String jobDescriptions;

    /**
     * 任职要求
     */
    @Schema(description = "任职要求", example = "本科以上学历，3年以上工作经验")
    private String jobRequirements;

    /**
     * 福利待遇
     */
    @Schema(description = "福利待遇", example = "五险一金、带薪年假、节日福利")
    private String jobBenefits;

    /**
     * 招聘人数
     */
    @Schema(description = "招聘人数", example = "10")
    private Integer hiringNum;

    /**
     * 培训需求
     */
    private String trainingNeeds;

    /**
     * 其他需求
     */
    @Schema(description = "其他需求", example = "技术支持、市场推广等")
    private String otherNeeds;

    /**
     * 入盟状态
     * 枚举值：joined(已入盟), not_joined(未入盟), applying(申请中)
     */
    private String allianceStatus;

    /**
     * 所属用户ID（企业归属用户）
     * 用于实现数据归属控制
     */
    private Long ownerUserId;

    // 枚举常量定义

    /**
     * 企业性质枚举
     */
    public enum CompanyNature {
        CENTRAL_SOE("central-soe", "央企"),
        STATE_OWNED("state-owned", "国企"),
        PRIVATE_LISTED("private-listed", "民营上市企业"),
        OTHER("other", "其他");

        private final String code;
        private final String description;

        CompanyNature(String code, String description) {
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
     * 行业类型枚举
     */
    public enum IndustryType {
        CONSTRUCTION("construction", "建筑施工"),
        TECHNOLOGY("technology", "通信技术"),
        MANUFACTURING("manufacturing", "制造业"),
        FINANCE("finance", "金融服务"),
        EDUCATION("education", "教育培训"),
        HEALTHCARE("healthcare", "医疗健康"),
        OTHER("other", "其他");

        private final String code;
        private final String description;

        IndustryType(String code, String description) {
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
     * 入盟状态枚举
     */
    public enum AllianceStatus {
        JOINED("joined", "已入盟"),
        NOT_JOINED("not_joined", "未入盟"),
        APPLYING("applying", "申请中");

        private final String code;
        private final String description;

        AllianceStatus(String code, String description) {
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
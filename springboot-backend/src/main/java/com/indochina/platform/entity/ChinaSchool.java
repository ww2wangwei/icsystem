package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

/**
 * 中国高校实体类
 * 对应数据库表：china_school
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("china_school")
public class ChinaSchool extends BaseEntity {

    /**
     * 高校名称
     */
    @NotBlank(message = "高校名称不能为空")
    @Size(max = 100, message = "高校名称长度不能超过100个字符")
    private String name;

    /**
     * 英文名称
     */
    @Size(max = 200, message = "英文名称长度不能超过200个字符")
    private String englishName;

    /**
     * 办学层次
     */
    @Size(max = 50, message = "办学层次长度不能超过50个字符")
    private String level;

    /**
     * 办学类型
     */
    @Size(max = 50, message = "办学类型长度不能超过50个字符")
    private String type;

    /**
     * 高校简介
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
     * 出海需求
     */
    private String overseasNeeds;

    /**
     * 合作项目
     */
    private String cooperationProjects;

    /**
     * 联合培养学生需求
     */
    private String jointTrainingNeeds;

    /**
     * 所在省份
     */
    @Size(max = 50, message = "省份名称长度不能超过50个字符")
    private String province;

    /**
     * 所在城市
     */
    @Size(max = 50, message = "城市名称长度不能超过50个字符")
    private String city;

    /**
     * 详细地址
     */
    private String address;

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
     * 联系地址（敏感信息）
     */
    private String contactAddress;

    /**
     * 入盟状态
     */
    private String allianceStatus;

    /**
     * 所属用户ID（院校归属用户）
     * 用于实现数据归属控制
     */
    private Long ownerUserId;

    // 辅助方法

    /**
     * 检查是否已入盟
     */
    public boolean isJoined() {
        return "joined".equals(this.allianceStatus);
    }

    /**
     * 设置为已入盟
     */
    public void setJoined() {
        this.allianceStatus = "joined";
    }

    /**
     * 设置为未入盟
     */
    public void setNotJoined() {
        this.allianceStatus = "not_joined";
    }

    /**
     * 获取脱敏后的联系人姓名
     * 显示首字符+***的格式
     */
    public String getMaskedContactName() {
        if (contactName == null || contactName.isEmpty()) {
            return null;
        }
        if (contactName.length() == 1) {
            return contactName.charAt(0) + "***";
        }
        return contactName.charAt(0) + "***";
    }

    /**
     * 获取脱敏后的联系电话
     * 显示前3位和后4位，中间用*代替
     */
    public String getMaskedContactPhone() {
        if (contactPhone == null || contactPhone.length() < 7) {
            return "***";
        }
        if (contactPhone.length() <= 7) {
            return contactPhone.substring(0, 3) + "***";
        }
        return contactPhone.substring(0, 3) + "***" + contactPhone.substring(contactPhone.length() - 4);
    }

    /**
     * 获取脱敏后的联系邮箱
     * 显示@前的首字符和@后的内容，中间用*代替
     */
    public String getMaskedContactEmail() {
        if (contactEmail == null || !contactEmail.contains("@")) {
            return "***";
        }
        String[] parts = contactEmail.split("@");
        if (parts[0].length() <= 1) {
            return parts[0] + "***@" + parts[1];
        }
        return parts[0].charAt(0) + "***@" + parts[1];
    }

    /**
     * 检查当前用户是否为数据拥有者
     */
    public boolean isOwnedBy(Long userId) {
        return userId != null && (userId.equals(this.ownerUserId) || userId.equals(this.getCreateBy()));
    }
}
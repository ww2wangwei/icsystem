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
 * 印尼高校实体类
 * 对应数据库表：indonesia_school
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("indonesia_school")
public class IndonesiaSchool extends BaseEntity {

    /**
     * 高校名称
     */
    @NotBlank(message = "高校名称不能为空")
    @Size(max = 200, message = "高校名称长度不能超过200个字符")
    private String name;

    /**
     * 英文名称
     */
    @Size(max = 200, message = "英文名称长度不能超过200个字符")
    private String englishName;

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
     * 学校照片URL列表(JSON格式存储)
     */
    private String photos;

    /**
     * 院系介绍
     */
    private String departmentIntroduction;

    /**
     * 主要专业(逗号分隔的字符串)
     */
    @TableField(value = "major_programs")
    private String majorPrograms;

    /**
     * 合作专业(逗号分隔的字符串)
     */
    @TableField(value = "cooperation_programs")
    private String cooperationPrograms;

    /**
     * 官网地址
     */
    @Size(max = 200, message = "官网地址长度不能超过200个字符")
    @Pattern(regexp = "^(https?://.+)?$", message = "官网地址格式不正确")
    private String website;

    /**
     * 学校性质
     * 枚举值：national_undergraduate(国立本科), private_undergraduate(私立本科), 
     *        national_polytechnic(国立理工), private_polytechnic(私立理工)
     */
    private String schoolNature;

    /**
     * 合作需求
     * 枚举值：overseas_training_room(海外实训室共建), talent_training(人才联合培养), 
     *        international_competition(国际技能比赛), faculty_exchange(师资交流), 
     *        student_skills(学生技能), comprehensive_project(综合项目), other(其他)
     */
    private String cooperationNeeds;

    /**
     * 合作需求详细内容
     */
    private String cooperationNeedsDetail;

    /**
     * 地理位置
     * 枚举值：java(爪哇岛), sumatra(苏门答腊岛), kalimantan(加里曼丹岛), 
     *        sulawesi(苏拉威西岛), papua(巴布亚岛), bali(巴厘岛), other(其他)
     */
    private String location;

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

    // 枚举常量定义

    /**
     * 学校性质枚举
     */
    public enum SchoolNature {
        NATIONAL_UNDERGRADUATE("national_undergraduate", "国立本科"),
        PRIVATE_UNDERGRADUATE("private_undergraduate", "私立本科"),
        NATIONAL_POLYTECHNIC("national_polytechnic", "国立理工"),
        PRIVATE_POLYTECHNIC("private_polytechnic", "私立理工");

        private final String code;
        private final String description;

        SchoolNature(String code, String description) {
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
     * 合作需求枚举
     */
    public enum CooperationNeeds {
        OVERSEAS_TRAINING_ROOM("overseas_training_room", "海外实训室共建"),
        TALENT_TRAINING("talent_training", "人才联合培养"),
        INTERNATIONAL_COMPETITION("international_competition", "国际技能比赛"),
        FACULTY_EXCHANGE("faculty_exchange", "师资交流"),
        STUDENT_SKILLS("student_skills", "学生技能"),
        COMPREHENSIVE_PROJECT("comprehensive_project", "综合项目"),
        OTHER("other", "其他");

        private final String code;
        private final String description;

        CooperationNeeds(String code, String description) {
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
     * 地理位置枚举
     */
    public enum Location {
        JAVA("java", "爪哇岛"),
        SUMATRA("sumatra", "苏门答腊岛"),
        KALIMANTAN("kalimantan", "加里曼丹岛"),
        SULAWESI("sulawesi", "苏拉威西岛"),
        PAPUA("papua", "巴布亚岛"),
        BALI("bali", "巴厘岛"),
        OTHER("other", "其他");

        private final String code;
        private final String description;

        Location(String code, String description) {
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

    /**
     * 获取学校性质描述
     */
    public String getSchoolNatureDescription() {
        if (schoolNature == null) {
            return null;
        }
        for (SchoolNature nature : SchoolNature.values()) {
            if (nature.getCode().equals(schoolNature)) {
                return nature.getDescription();
            }
        }
        return schoolNature;
    }

    /**
     * 获取合作需求描述
     */
    public String getCooperationNeedsDescription() {
        if (cooperationNeeds == null) {
            return null;
        }
        for (CooperationNeeds needs : CooperationNeeds.values()) {
            if (needs.getCode().equals(cooperationNeeds)) {
                return needs.getDescription();
            }
        }
        return cooperationNeeds;
    }

    /**
     * 获取地理位置描述
     */
    public String getLocationDescription() {
        if (location == null) {
            return null;
        }
        for (Location loc : Location.values()) {
            if (loc.getCode().equals(location)) {
                return loc.getDescription();
            }
        }
        return location;
    }
}
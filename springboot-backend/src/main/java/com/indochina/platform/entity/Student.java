package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * 留学生实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("student")
@Schema(description = "留学生实体")
public class Student extends BaseEntity {

    /**
     * 关联用户ID（留学生账号）
     * 确保一个留学生用户只能有一条简历记录
     */
    @TableField("user_id")
    @Schema(description = "关联用户ID", example = "1")
    private Long userId;

    /**
     * 学生姓名
     */
    @TableField("name")
    @Schema(description = "学生姓名", example = "李明")
    @NotBlank(message = "学生姓名不能为空")
    @Size(max = 50, message = "学生姓名长度不能超过50个字符")
    private String name;

    /**
     * 性别
     */
    @TableField("gender")
    @Schema(description = "性别")
    @NotNull(message = "性别不能为空")
    private Gender gender;

    /**
     * 国籍
     */
    @TableField("nationality")
    @Schema(description = "国籍", example = "中国")
    @NotBlank(message = "国籍不能为空")
    @Size(max = 50, message = "国籍长度不能超过50个字符")
    private String nationality;

    /**
     * 邮箱
     */
    @TableField("email")
    @Schema(description = "邮箱", example = "student@example.com")
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    /**
     * 联系电话
     */
    @TableField("phone")
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    private String phone;

    /**
     * 就读院校
     */
    @TableField("school")
    @Size(max = 100, message = "就读院校长度不能超过100个字符")
    private String school;

    /**
     * 入学年份
     */
    @TableField("enrollment_year")
    @Min(value = 1900, message = "入学年份不能早于1900年")
    @Max(value = 2100, message = "入学年份不能晚于2100年")
    private Integer enrollmentYear;

    /**
     * 毕业年份
     */
    @TableField("graduation_year")
    @Min(value = 1900, message = "毕业年份不能早于1900年")
    @Max(value = 2100, message = "毕业年份不能晚于2100年")
    private Integer graduationYear;

    /**
     * 学历层次
     */
    @TableField("education_level")
    private EducationLevel educationLevel;

    /**
     * 专业
     */
    @TableField("major")
    @Size(max = 100, message = "专业长度不能超过100个字符")
    private String major;

    /**
     * 中文水平
     */
    @TableField("chinese_level")
    private ChineseLevel chineseLevel;

    /**
     * 职业目标
     */
    @TableField("career_goal")
    private String careerGoal;

    /**
     * 期望薪资
     */
    @TableField("expected_salary")
    private String expectedSalary;

    /**
     * 技能特长
     */
    @TableField("skills")
    private String skills;

    /**
     * 简历文件URL
     */
    @TableField("resume_url")
    private String resumeUrl;

    /**
     * 简历状态
     */
    @TableField("status")
    private ResumeStatus status;

    /**
     * 审核意见
     */
    @TableField("review_notes")
    private String reviewNotes;

    /**
     * 审核人
     */
    @TableField("reviewed_by")
    private Long reviewedBy;

    /**
     * 审核时间
     */
    @TableField("reviewed_at")
    private LocalDateTime reviewedAt;

    /**
     * 性别枚举
     */
    public enum Gender {
        MALE("male", "男"),
        FEMALE("female", "女");

        @EnumValue
        @JsonValue
        private final String code;
        private final String description;

        Gender(String code, String description) {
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
     * 学历层次枚举
     */
    public enum EducationLevel {
        BACHELOR("bachelor", "本科"),
        MASTER("master", "硕士"),
        PHD("phd", "博士"),
        VOCATIONAL("vocational", "高职"),
        OTHER("other", "其他");

        @EnumValue
        @JsonValue
        private final String code;
        private final String description;

        EducationLevel(String code, String description) {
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
     * 中文水平枚举
     */
    public enum ChineseLevel {
        BEGINNER("beginner", "初级"),
        INTERMEDIATE("intermediate", "中级"),
        ADVANCED("advanced", "高级"),
        NATIVE("native", "母语水平");

        @EnumValue
        @JsonValue
        private final String code;
        private final String description;

        ChineseLevel(String code, String description) {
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
     * 简历状态枚举
     */
    public enum ResumeStatus {
        PENDING("pending", "待审核"),
        APPROVED("approved", "审核通过"),
        REJECTED("rejected", "审核未通过");

        @EnumValue
        @JsonValue
        private final String code;
        private final String description;

        ResumeStatus(String code, String description) {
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
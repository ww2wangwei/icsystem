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
import java.time.LocalDate;

/**
 * 联盟成员实体类
 * 对应数据库表：alliance_member
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("alliance_member")
public class AllianceMember extends BaseEntity {

    /**
     * 联盟ID
     */
    @NotNull(message = "联盟ID不能为空")
    private Long allianceId;

    /**
     * 成员名称
     */
    @NotBlank(message = "成员名称不能为空")
    @Size(max = 200, message = "成员名称长度不能超过200个字符")
    @TableField("name")
    private String memberName;

    /**
     * 成员类型
     * 枚举值：school(院校), company(企业), government(政府机构), research(科研院所), other(其他)
     */
    @NotNull(message = "成员类型不能为空")
    @TableField("type")
    private MemberType memberType;



    /**
     * 加入时间
     */
    @TableField("join_date")
    private LocalDate joinDate;

    /**
     * 成员状态
     * 枚举值：active(活跃), inactive(不活跃), suspended(暂停), withdrawn(退出)
     */
    @TableField("status")
    private MemberStatus memberStatus;

    /**
     * 成员简介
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





    // 枚举常量定义

    /**
     * 成员类型枚举
     */
    public enum MemberType {
        china_university("china_university", "中国高校"),
        indonesia_university("indonesia_university", "印尼高校"),
        china_company("china_company", "中资企业");

        private final String code;
        private final String description;

        MemberType(String code, String description) {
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
     * 成员状态枚举
     */
    public enum MemberStatus {
        active("active", "活跃"),
        inactive("inactive", "非活跃");

        private final String code;
        private final String description;

        MemberStatus(String code, String description) {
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
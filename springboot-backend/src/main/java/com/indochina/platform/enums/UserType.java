package com.indochina.platform.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户类型枚举
 * 定义系统中所有用户类型及其对应的数据库值和描述
 */
@Getter
@AllArgsConstructor
public enum UserType {
    
    /**
     * 中方院校用户
     * 可管理自己院校的中国高校信息
     */
    CHINA_UNIVERSITY("china_university", "中方院校"),
    
    /**
     * 留学生用户
     * 可提交简历，无后台权限
     */
    STUDENT("student", "留学生"),
    
    /**
     * 印尼院校用户
     * 可管理自己院校的印尼高校信息
     */
    INDONESIA_UNIVERSITY("indonesia_university", "印尼院校"),
    
    /**
     * 中资企业用户
     * 可管理自己企业的信息
     */
    CHINA_COMPANY("china_company", "中资企业"),
    
    /**
     * 管理员
     * 除系统管理外的所有权限
     */
    ADMIN("admin", "管理员"),
    
    /**
     * 超级管理员
     * 拥有所有权限
     */
    SUPER_ADMIN("super_admin", "超级管理员");
    
    /**
     * 数据库存储值
     */
    @EnumValue
    @JsonValue
    private final String value;
    
    /**
     * 显示名称
     */
    private final String label;
    
    /**
     * 根据数据库值获取枚举
     * @param value 数据库值
     * @return 对应的枚举，如果没找到则返回null
     */
    public static UserType fromValue(String value) {
        for (UserType userType : UserType.values()) {
            if (userType.getValue().equals(value)) {
                return userType;
            }
        }
        return null;
    }
    
    /**
     * 检查是否是管理员类型用户
     * @return true如果是管理员或超级管理员
     */
    public boolean isAdmin() {
        return this == ADMIN || this == SUPER_ADMIN;
    }
    
    /**
     * 检查是否是超级管理员
     * @return true如果是超级管理员
     */
    public boolean isSuperAdmin() {
        return this == SUPER_ADMIN;
    }
    
    /**
     * 检查是否是前台用户（非管理员）
     * @return true如果是前台用户
     */
    public boolean isFrontendUser() {
        return this == CHINA_UNIVERSITY || this == INDONESIA_UNIVERSITY || 
               this == CHINA_COMPANY || this == STUDENT;
    }
}
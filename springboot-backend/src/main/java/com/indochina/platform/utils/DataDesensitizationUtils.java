package com.indochina.platform.utils;

import com.indochina.platform.entity.ChinaSchool;
import com.indochina.platform.entity.IndonesiaSchool;
import org.springframework.stereotype.Component;

/**
 * 数据脱敏工具类
 * 用于处理敏感信息的脱敏显示
 * 
 * @author System
 * @since 2024-01-01
 */
@Component
public class DataDesensitizationUtils {

    /**
     * 脱敏标识符
     */
    private static final String MASK_SYMBOL = "***";

    /**
     * 对中国高校数据进行脱敏处理
     * 
     * @param school 原始高校数据
     * @param shouldMask 是否需要脱敏
     * @return 脱敏后的高校数据
     */
    public ChinaSchool maskChinaSchoolSensitiveData(ChinaSchool school, boolean shouldMask) {
        if (!shouldMask || school == null) {
            return school;
        }

        // 创建副本以避免修改原对象
        ChinaSchool maskedSchool = new ChinaSchool();
        copyBasicChinaSchoolData(school, maskedSchool);
        
        // 脱敏敏感信息
        maskedSchool.setContactName(maskString(school.getContactName()));
        maskedSchool.setContactPosition(maskString(school.getContactPosition()));
        maskedSchool.setContactPhone(maskString(school.getContactPhone()));
        maskedSchool.setContactEmail(maskString(school.getContactEmail()));
        maskedSchool.setContactAddress(maskString(school.getContactAddress()));
        
        return maskedSchool;
    }

    /**
     * 对印尼高校数据进行脱敏处理
     * 
     * @param school 原始高校数据
     * @param shouldMask 是否需要脱敏
     * @return 脱敏后的高校数据
     */
    public IndonesiaSchool maskIndonesiaSchoolSensitiveData(IndonesiaSchool school, boolean shouldMask) {
        if (!shouldMask || school == null) {
            return school;
        }

        // 创建副本以避免修改原对象
        IndonesiaSchool maskedSchool = new IndonesiaSchool();
        copyBasicIndonesiaSchoolData(school, maskedSchool);
        
        // 脱敏敏感信息
        maskedSchool.setContactName(maskString(school.getContactName()));
        maskedSchool.setContactPosition(maskString(school.getContactPosition()));
        maskedSchool.setContactPhone(maskString(school.getContactPhone()));
        maskedSchool.setContactEmail(maskString(school.getContactEmail()));
        maskedSchool.setContactAddress(maskString(school.getContactAddress()));
        
        return maskedSchool;
    }

    /**
     * 对学生数据进行脱敏处理
     * 
     * @param student 原始学生数据
     * @return 脱敏后的学生数据
     */
    public com.indochina.platform.entity.Student desensitizeStudent(com.indochina.platform.entity.Student student) {
        if (student == null) {
            return null;
        }

        // 创建副本以避免修改原对象
        com.indochina.platform.entity.Student maskedStudent = new com.indochina.platform.entity.Student();
        copyBasicStudentData(student, maskedStudent);
        
        // 脱敏敏感信息（只脱敏实际存在的字段）
        maskedStudent.setPhone(maskString(student.getPhone()));
        maskedStudent.setEmail(maskString(student.getEmail()));
        
        return maskedStudent;
    }

    /**
     * 判断用户是否有权限查看完整敏感信息
     * 
     * @param currentUserId 当前用户ID
     * @param userRole 用户角色
     * @param ownerUserId 数据拥有者ID
     * @return true表示可以查看完整信息，false表示需要脱敏
     */
    public boolean canViewFullSensitiveData(Long currentUserId, String userRole, Long ownerUserId) {
        // 管理员和超级管理员可以查看所有完整信息
        if ("ADMIN".equals(userRole) || "SUPER_ADMIN".equals(userRole)) {
            return true;
        }
        
        // 数据拥有者可以查看自己的完整信息
        if (currentUserId != null && currentUserId.equals(ownerUserId)) {
            return true;
        }
        
        // 其他情况需要脱敏
        return false;
    }

    /**
     * 字符串脱敏处理
     * 
     * @param originalString 原始字符串
     * @return 脱敏后的字符串
     */
    private String maskString(String originalString) {
        if (originalString == null || originalString.trim().isEmpty()) {
            return originalString;
        }
        return MASK_SYMBOL;
    }

    /**
     * 检查学校数据是否包含敏感信息
     * 
     * @param school 学校对象
     * @return true表示包含敏感信息，false表示不包含
     */
    public boolean hasSensitiveData(Object school) {
        if (school == null) {
            return false;
        }
        
        // 中国高校和印尼高校都包含敏感的联系人信息
        if (school instanceof ChinaSchool || school instanceof IndonesiaSchool) {
            return true;
        }
        
        return false;
    }

    /**
     * 复制学生基础数据（非敏感信息）
     * 
     * @param source 源对象
     * @param target 目标对象
     */
    private void copyBasicStudentData(com.indochina.platform.entity.Student source, com.indochina.platform.entity.Student target) {
        target.setId(source.getId());
        target.setUserId(source.getUserId());
        target.setName(source.getName());
        target.setGender(source.getGender());
        target.setNationality(source.getNationality());
        target.setSchool(source.getSchool());
        target.setEnrollmentYear(source.getEnrollmentYear());
        target.setGraduationYear(source.getGraduationYear());
        target.setEducationLevel(source.getEducationLevel());
        target.setMajor(source.getMajor());
        target.setChineseLevel(source.getChineseLevel());
        target.setCareerGoal(source.getCareerGoal());
        target.setExpectedSalary(source.getExpectedSalary());
        target.setSkills(source.getSkills());
        target.setResumeUrl(source.getResumeUrl());
        target.setStatus(source.getStatus());
        target.setReviewNotes(source.getReviewNotes());
        target.setReviewedBy(source.getReviewedBy());
        target.setReviewedAt(source.getReviewedAt());
        target.setCreateTime(source.getCreateTime());
        target.setUpdateTime(source.getUpdateTime());
        target.setCreateBy(source.getCreateBy());
        target.setUpdateBy(source.getUpdateBy());
    }

    /**
     * 复制中国高校基础数据（非敏感信息）
     * 
     * @param source 源对象
     * @param target 目标对象
     */
    private void copyBasicChinaSchoolData(ChinaSchool source, ChinaSchool target) {
        target.setId(source.getId());
        target.setName(source.getName());
        target.setEnglishName(source.getEnglishName());
        target.setLevel(source.getLevel());
        target.setType(source.getType());
        target.setDescription(source.getDescription());
        target.setLogoUrl(source.getLogoUrl());
        target.setWebsite(source.getWebsite());
        target.setOverseasNeeds(source.getOverseasNeeds());
        target.setCooperationProjects(source.getCooperationProjects());
        target.setProvince(source.getProvince());
        target.setCity(source.getCity());
        target.setAddress(source.getAddress());
        target.setAllianceStatus(source.getAllianceStatus());
        target.setOwnerUserId(source.getOwnerUserId());
        target.setCreateTime(source.getCreateTime());
        target.setUpdateTime(source.getUpdateTime());
        target.setCreateBy(source.getCreateBy());
        target.setUpdateBy(source.getUpdateBy());
    }

    /**
     * 复制印尼高校基础数据（非敏感信息）
     * 
     * @param source 源对象
     * @param target 目标对象
     */
    private void copyBasicIndonesiaSchoolData(IndonesiaSchool source, IndonesiaSchool target) {
        target.setId(source.getId());
        target.setName(source.getName());
        target.setEnglishName(source.getEnglishName());
        target.setDescription(source.getDescription());
        target.setLogoUrl(source.getLogoUrl());
        target.setPhotos(source.getPhotos()); // 添加photos字段复制
        target.setWebsite(source.getWebsite());
        target.setSchoolNature(source.getSchoolNature());
        target.setCooperationNeeds(source.getCooperationNeeds());
        target.setCooperationNeedsDetail(source.getCooperationNeedsDetail());
        target.setLocation(source.getLocation());
        target.setAddress(source.getAddress());
        target.setAllianceStatus(source.getAllianceStatus());
        target.setOwnerUserId(source.getOwnerUserId());
        target.setCreateTime(source.getCreateTime());
        target.setUpdateTime(source.getUpdateTime());
        target.setCreateBy(source.getCreateBy());
        target.setUpdateBy(source.getUpdateBy());
    }
}
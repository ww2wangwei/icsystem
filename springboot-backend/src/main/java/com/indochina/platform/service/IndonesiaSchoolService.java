package com.indochina.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.IndonesiaSchool;

import java.util.List;

/**
 * 印尼高校业务逻辑接口
 */
public interface IndonesiaSchoolService extends BaseService<IndonesiaSchool> {

    /**
     * 分页查询印尼高校
     * 
     * @param page 分页参数
     * @param name 学校名称（模糊查询）
     * @param schoolNature 学校性质
     * @param cooperationNeeds 合作需求
     * @param location 地理位置
     * @param allianceStatus 入盟状态
     * @param ownerOnly 是否只查询自己拥有的数据
     * @param currentUserId 当前用户ID
     * @param maskSensitive 是否脱敏敏感信息
     * @return 分页结果
     */
    IPage<IndonesiaSchool> getSchoolPage(Page<IndonesiaSchool> page, String name, String schoolNature, 
                                        String cooperationNeeds, String location, String allianceStatus,
                                        Boolean ownerOnly, Long currentUserId, Boolean maskSensitive);

    /**
     * 获取所有印尼高校列表
     * 
     * @param name 学校名称（模糊查询）
     * @param schoolNature 学校性质
     * @param cooperationNeeds 合作需求
     * @param location 地理位置
     * @param allianceStatus 入盟状态
     * @param ownerOnly 是否只查询自己拥有的数据
     * @param currentUserId 当前用户ID
     * @param maskSensitive 是否脱敏敏感信息
     * @return 高校列表
     */
    List<IndonesiaSchool> getAllSchools(String name, String schoolNature, String cooperationNeeds, 
                                       String location, String allianceStatus, Boolean ownerOnly, 
                                       Long currentUserId, Boolean maskSensitive);

    /**
     * 根据ID获取高校详情
     * 
     * @param id 高校ID
     * @param currentUserId 当前用户ID
     * @param maskSensitive 是否脱敏敏感信息
     * @return 高校详情
     */
    IndonesiaSchool getSchoolById(Long id, Long currentUserId, Boolean maskSensitive);

    /**
     * 创建高校
     * 
     * @param school 高校信息
     * @param currentUserId 当前用户ID
     * @return 创建结果
     */
    boolean createSchool(IndonesiaSchool school, Long currentUserId);

    /**
     * 更新高校信息
     * 
     * @param school 高校信息
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateSchool(IndonesiaSchool school, Long currentUserId);

    /**
     * 删除高校
     * 
     * @param id 高校ID
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean deleteSchool(Long id, Long currentUserId);

    /**
     * 批量删除高校
     * 
     * @param ids 高校ID列表
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean batchDeleteSchools(List<Long> ids, Long currentUserId);

    /**
     * 转移高校所有权
     * 
     * @param schoolId 高校ID
     * @param newOwnerId 新拥有者用户ID
     * @param currentUserId 当前用户ID
     * @return 转移结果
     */
    boolean transferOwnership(Long schoolId, Long newOwnerId, Long currentUserId);

    /**
     * 更新高校入盟状态
     * 
     * @param schoolId 高校ID
     * @param allianceStatus 入盟状态
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateAllianceStatus(Long schoolId, String allianceStatus, Long currentUserId);

    /**
     * 批量更新入盟状态
     * 
     * @param ids 高校ID列表
     * @param allianceStatus 入盟状态
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean batchUpdateAllianceStatus(List<Long> ids, String allianceStatus, Long currentUserId);

    /**
     * 获取统计信息
     * 
     * @param currentUserId 当前用户ID
     * @param ownerOnly 是否只统计自己拥有的数据
     * @return 统计信息
     */
    Object getStatistics(Long currentUserId, Boolean ownerOnly);

    /**
     * 检查数据权限
     * 
     * @param schoolId 高校ID
     * @param currentUserId 当前用户ID
     * @return 是否有权限
     */
    boolean hasPermission(Long schoolId, Long currentUserId);

    /**
     * 对敏感信息进行脱敏处理
     * 
     * @param school 高校对象
     * @param currentUserId 当前用户ID
     * @return 脱敏后的高校对象
     */
    IndonesiaSchool maskSensitiveInfo(IndonesiaSchool school, Long currentUserId);

    /**
     * 导出印尼高校数据到Excel
     * @param queryParams 查询参数
     * @param maskSensitive 是否脱敏敏感信息
     * @return Excel文件字节数组
     */
    byte[] exportToExcel(java.util.Map<String, Object> queryParams, Boolean maskSensitive);

    /**
     * 从Excel导入印尼高校数据
     * @param file Excel文件
     * @param currentUserId 当前用户ID
     * @return 导入结果
     */
    java.util.Map<String, Object> importFromExcel(org.springframework.web.multipart.MultipartFile file, Long currentUserId);

    /**
     * 生成印尼高校导入模板
     * @return Excel模板文件字节数组
     */
    byte[] generateImportTemplate();
}
package com.indochina.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.Company;

import java.util.List;

/**
 * 企业业务逻辑接口
 */
public interface CompanyService extends BaseService<Company> {

    /**
     * 分页查询企业
     * 
     * @param page 分页参数
     * @param name 企业名称（模糊查询）
     * @param companyNature 企业性质
     * @param industryType 行业类型
     * @param city 所在城市
     * @param allianceStatus 入盟状态
     * @param ownerOnly 是否只查询自己拥有的数据
     * @param currentUserId 当前用户ID
     * @param maskSensitive 是否脱敏敏感信息
     * @return 分页结果
     */
    IPage<Company> getCompanyPage(Page<Company> page, String name, String companyNature, 
                                 String industryType, String city, String allianceStatus,
                                 Boolean ownerOnly, Long currentUserId, Boolean maskSensitive);

    /**
     * 根据ID获取企业详情
     * 
     * @param id 企业ID
     * @param currentUserId 当前用户ID
     * @param maskSensitive 是否脱敏敏感信息
     * @return 企业详情
     */
    Company getCompanyById(Long id, Long currentUserId, Boolean maskSensitive);

    /**
     * 创建企业
     * 
     * @param company 企业信息
     * @param currentUserId 当前用户ID
     * @return 创建结果
     */
    boolean createCompany(Company company, Long currentUserId);

    /**
     * 前台用户创建企业（专用方法）
     * 中资企业用户在前台创建企业时使用，自动设置所有权关系
     * 
     * @param company 企业信息
     * @param currentUserId 当前用户ID
     * @return 创建结果
     */
    boolean createCompanyForFrontend(Company company, Long currentUserId);

    /**
     * 更新企业信息
     * 
     * @param company 企业信息
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateCompany(Company company, Long currentUserId);

    /**
     * 删除企业
     * 
     * @param id 企业ID
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean deleteCompany(Long id, Long currentUserId);

    /**
     * 批量删除企业
     * 
     * @param ids 企业ID列表
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean batchDeleteCompanies(List<Long> ids, Long currentUserId);

    /**
     * 转移企业所有权
     * 
     * @param companyId 企业ID
     * @param newOwnerId 新拥有者用户ID
     * @param currentUserId 当前用户ID
     * @return 转移结果
     */
    boolean transferOwnership(Long companyId, Long newOwnerId, Long currentUserId);

    /**
     * 更新企业入盟状态
     * 
     * @param companyId 企业ID
     * @param allianceStatus 入盟状态
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateAllianceStatus(Long companyId, String allianceStatus, Long currentUserId);

    /**
     * 批量更新入盟状态
     * 
     * @param ids 企业ID列表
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
     * 根据拥有者ID获取企业列表
     * 
     * @param ownerId 拥有者用户ID
     * @param maskSensitive 是否脱敏敏感信息
     * @return 企业列表
     */
    List<Company> getCompaniesByOwnerId(Long ownerId, Boolean maskSensitive);

    /**
     * 检查用户是否有企业权限
     * 
     * @param companyId 企业ID
     * @param currentUserId 当前用户ID
     * @return 是否有权限
     */
    boolean hasPermission(Long companyId, Long currentUserId);

    /**
     * 对敏感信息进行脱敏处理
     * 
     * @param company 企业对象
     * @param currentUserId 当前用户ID
     * @return 脱敏后的企业对象
     */
    Company maskSensitiveInfo(Company company, Long currentUserId);

    /**
     * 导出企业数据到Excel
     * @param queryParams 查询参数
     * @return Excel文件字节数组
     */
    byte[] exportToExcel(java.util.Map<String, Object> queryParams);

    /**
     * 从Excel导入企业数据
     * @param file Excel文件
     * @param currentUserId 当前用户ID
     * @return 导入结果
     */
    java.util.Map<String, Object> importFromExcel(org.springframework.web.multipart.MultipartFile file, Long currentUserId);

    /**
     * 生成企业导入模板
     * @return Excel模板文件字节数组
     */
    byte[] generateImportTemplate();
}
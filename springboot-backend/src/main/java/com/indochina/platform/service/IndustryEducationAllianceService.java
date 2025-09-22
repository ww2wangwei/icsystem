package com.indochina.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.IndustryEducationAlliance;

import java.util.List;

/**
 * 产教联盟业务逻辑接口
 */
public interface IndustryEducationAllianceService extends BaseService<IndustryEducationAlliance> {

    /**
     * 分页查询产教联盟
     * 
     * @param page 分页参数
     * @param name 联盟名称（模糊查询）
     * @param allianceType 联盟类型
     * @param allianceScale 联盟规模
     * @param mainField 主要领域
     * @param status 联盟状态
     * @param ownerOnly 是否只查询自己拥有的数据
     * @param currentUserId 当前用户ID
     * @return 分页结果
     */
    IPage<IndustryEducationAlliance> getAlliancePage(Page<IndustryEducationAlliance> page, String name, 
                                                    String allianceType, String allianceScale, String mainField, 
                                                    String status, Boolean ownerOnly, Long currentUserId);

    /**
     * 根据ID获取联盟详情
     * 
     * @param id 联盟ID
     * @param currentUserId 当前用户ID
     * @return 联盟详情
     */
    IndustryEducationAlliance getAllianceById(Long id, Long currentUserId);

    /**
     * 创建联盟
     * 
     * @param alliance 联盟信息
     * @param currentUserId 当前用户ID
     * @return 创建结果
     */
    boolean createAlliance(IndustryEducationAlliance alliance, Long currentUserId);

    /**
     * 更新联盟信息
     * 
     * @param alliance 联盟信息
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateAlliance(IndustryEducationAlliance alliance, Long currentUserId);

    /**
     * 删除联盟
     * 
     * @param id 联盟ID
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean deleteAlliance(Long id, Long currentUserId);

    /**
     * 批量删除联盟
     * 
     * @param ids 联盟ID列表
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean batchDeleteAlliances(List<Long> ids, Long currentUserId);

    /**
     * 转移联盟所有权
     * 
     * @param allianceId 联盟ID
     * @param newOwnerId 新拥有者用户ID
     * @param currentUserId 当前用户ID
     * @return 转移结果
     */
    boolean transferOwnership(Long allianceId, Long newOwnerId, Long currentUserId);

    /**
     * 更新联盟状态
     * 
     * @param allianceId 联盟ID
     * @param status 联盟状态
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateAllianceStatus(Long allianceId, String status, Long currentUserId);

    /**
     * 批量更新联盟状态
     * 
     * @param ids 联盟ID列表
     * @param status 联盟状态
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean batchUpdateAllianceStatus(List<Long> ids, String status, Long currentUserId);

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
     * @param allianceId 联盟ID
     * @param currentUserId 当前用户ID
     * @return 是否有权限
     */
    boolean hasPermission(Long allianceId, Long currentUserId);



    /**
     * 导出联盟数据到Excel
     * @param queryParams 查询参数
     * @return Excel文件字节数组
     */
    byte[] exportToExcel(java.util.Map<String, Object> queryParams);

    /**
     * 从Excel导入联盟数据
     * @param file Excel文件
     * @param currentUserId 当前用户ID
     * @return 导入结果
     */
    java.util.Map<String, Object> importFromExcel(org.springframework.web.multipart.MultipartFile file, Long currentUserId);

    /**
     * 生成联盟导入模板
     * @return Excel模板文件字节数组
     */
    byte[] generateImportTemplate();
}
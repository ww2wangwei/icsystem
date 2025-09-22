package com.indochina.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.AllianceProject;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 联盟项目业务逻辑接口
 */
public interface AllianceProjectService extends BaseService<AllianceProject> {

    /**
     * 分页查询联盟项目
     * 
     * @param page 分页参数
     * @param allianceId 联盟ID
     * @param projectName 项目名称（模糊查询）
     * @param projectCode 项目编号
     * @param projectType 项目类型
     * @param projectStatus 项目状态
     * @param projectPriority 项目优先级
     * @param leadUnit 牵头单位
     * @param ownerOnly 是否只查询自己拥有的数据
     * @param currentUserId 当前用户ID
     * @return 分页结果
     */
    IPage<AllianceProject> getProjectPage(Page<AllianceProject> page, Long allianceId, String projectName, 
                                         String projectCode, String projectType, String projectStatus, 
                                         String projectPriority, String leadUnit, Boolean ownerOnly, 
                                         Long currentUserId);

    /**
     * 根据ID获取项目详情
     * 
     * @param id 项目ID
     * @param currentUserId 当前用户ID
     * @return 项目详情
     */
    AllianceProject getProjectById(Long id, Long currentUserId);

    /**
     * 创建联盟项目
     * 
     * @param project 项目信息
     * @param currentUserId 当前用户ID
     * @return 创建结果
     */
    boolean createProject(AllianceProject project, Long currentUserId);

    /**
     * 更新项目信息
     * 
     * @param project 项目信息
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateProject(AllianceProject project, Long currentUserId);

    /**
     * 删除项目
     * 
     * @param id 项目ID
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean deleteProject(Long id, Long currentUserId);

    /**
     * 批量删除项目
     * 
     * @param ids 项目ID列表
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean batchDeleteProjects(List<Long> ids, Long currentUserId);

    /**
     * 转移项目所有权
     * 
     * @param projectId 项目ID
     * @param newOwnerId 新拥有者用户ID
     * @param currentUserId 当前用户ID
     * @return 转移结果
     */
    boolean transferOwnership(Long projectId, Long newOwnerId, Long currentUserId);

    /**
     * 更新项目状态
     * 
     * @param projectId 项目ID
     * @param projectStatus 项目状态
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateProjectStatus(Long projectId, String projectStatus, Long currentUserId);

    /**
     * 批量更新项目状态
     * 
     * @param ids 项目ID列表
     * @param projectStatus 项目状态
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean batchUpdateProjectStatus(List<Long> ids, String projectStatus, Long currentUserId);

    /**
     * 更新项目进度
     * 
     * @param projectId 项目ID
     * @param progress 项目进度（0-100）
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateProjectProgress(Long projectId, Integer progress, Long currentUserId);

    /**
     * 更新项目预算
     * 
     * @param projectId 项目ID
     * @param budget 项目预算
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateProjectBudget(Long projectId, BigDecimal budget, Long currentUserId);

    /**
     * 更新项目实际花费
     * 
     * @param projectId 项目ID
     * @param actualCost 实际花费
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateProjectActualCost(Long projectId, BigDecimal actualCost, Long currentUserId);

    /**
     * 根据联盟ID获取项目列表
     * 
     * @param allianceId 联盟ID
     * @param currentUserId 当前用户ID
     * @return 项目列表
     */
    List<AllianceProject> getProjectsByAllianceId(Long allianceId, Long currentUserId);

    /**
     * 根据项目状态获取项目列表
     * 
     * @param projectStatus 项目状态
     * @param currentUserId 当前用户ID
     * @return 项目列表
     */
    List<AllianceProject> getProjectsByStatus(String projectStatus, Long currentUserId);

    /**
     * 获取即将到期的项目列表
     * 
     * @param days 天数（多少天内到期）
     * @param currentUserId 当前用户ID
     * @return 项目列表
     */
    List<AllianceProject> getProjectsDueSoon(Integer days, Long currentUserId);

    /**
     * 获取统计信息
     * 
     * @param allianceId 联盟ID（可选）
     * @param currentUserId 当前用户ID
     * @param ownerOnly 是否只统计自己拥有的数据
     * @return 统计信息
     */
    Object getStatistics(Long allianceId, Long currentUserId, Boolean ownerOnly);

    /**
     * 检查数据权限
     * 
     * @param projectId 项目ID
     * @param currentUserId 当前用户ID
     * @return 是否有权限
     */
    boolean hasPermission(Long projectId, Long currentUserId);



    /**
     * 导出项目数据到Excel
     * @param queryParams 查询参数
     * @return Excel文件字节数组
     */
    byte[] exportToExcel(java.util.Map<String, Object> queryParams);

    /**
     * 从Excel导入项目数据
     * @param file Excel文件
     * @param currentUserId 当前用户ID
     * @return 导入结果
     */
    java.util.Map<String, Object> importFromExcel(org.springframework.web.multipart.MultipartFile file, Long currentUserId);

    /**
     * 生成项目导入模板
     * @return Excel模板文件字节数组
     */
    byte[] generateImportTemplate();
    
    /**
     * 获取合作项目数量变化趋势
     * @param period 时间周期：month(月度), quarter(季度), year(年度)
     * @param limit 返回数据点数量
     * @return 项目趋势数据
     */
    List<java.util.Map<String, Object>> getProjectTrend(String period, Integer limit);
}
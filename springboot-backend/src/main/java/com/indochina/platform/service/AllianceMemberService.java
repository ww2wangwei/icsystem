package com.indochina.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.AllianceMember;

import java.util.List;

/**
 * 联盟成员业务逻辑接口
 */
public interface AllianceMemberService extends BaseService<AllianceMember> {

    /**
     * 分页查询联盟成员
     * 
     * @param page 分页参数
     * @param allianceId 联盟ID
     * @param name 成员名称（模糊查询）
     * @param type 成员类型
     * @param status 成员状态
     * @param currentUserId 当前用户ID
     * @return 分页结果
     */
    IPage<AllianceMember> getMemberPage(Page<AllianceMember> page, Long allianceId, String name, 
                                       String type, String status, Long currentUserId);

    /**
     * 根据ID获取成员详情
     * 
     * @param id 成员ID
     * @param currentUserId 当前用户ID
     * @return 成员详情
     */
    AllianceMember getMemberById(Long id, Long currentUserId);

    /**
     * 创建联盟成员
     * 
     * @param member 成员信息
     * @param currentUserId 当前用户ID
     * @return 创建结果
     */
    boolean createMember(AllianceMember member, Long currentUserId);

    /**
     * 更新成员信息
     * 
     * @param member 成员信息
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateMember(AllianceMember member, Long currentUserId);

    /**
     * 删除成员
     * 
     * @param id 成员ID
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean deleteMember(Long id, Long currentUserId);

    /**
     * 批量删除成员
     * 
     * @param ids 成员ID列表
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean batchDeleteMembers(List<Long> ids, Long currentUserId);

    /**
     * 转移成员所有权（暂不支持）
     * 
     * @param memberId 成员ID
     * @param newOwnerId 新拥有者用户ID
     * @param currentUserId 当前用户ID
     * @return 转移结果
     */
    boolean transferOwnership(Long memberId, Long newOwnerId, Long currentUserId);

    /**
     * 更新成员状态
     * 
     * @param memberId 成员ID
     * @param status 成员状态
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateMemberStatus(Long memberId, String status, Long currentUserId);

    /**
     * 批量更新成员状态
     * 
     * @param ids 成员ID列表
     * @param status 成员状态
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean batchUpdateMemberStatus(List<Long> ids, String status, Long currentUserId);

    /**
     * 更新成员角色（暂不支持）
     * 
     * @param memberId 成员ID
     * @param memberRole 成员角色
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateMemberRole(Long memberId, String memberRole, Long currentUserId);

    /**
     * 根据联盟ID获取成员列表
     * 
     * @param allianceId 联盟ID
     * @param currentUserId 当前用户ID
     * @return 成员列表
     */
    List<AllianceMember> getMembersByAllianceId(Long allianceId, Long currentUserId);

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
     * @param memberId 成员ID
     * @param currentUserId 当前用户ID
     * @return 是否有权限
     */
    boolean hasPermission(Long memberId, Long currentUserId);



    /**
     * 导出成员数据到Excel
     * @param queryParams 查询参数
     * @return Excel文件字节数组
     */
    byte[] exportToExcel(java.util.Map<String, Object> queryParams);

    /**
     * 从Excel导入成员数据
     * @param file Excel文件
     * @param currentUserId 当前用户ID
     * @return 导入结果
     */
    java.util.Map<String, Object> importFromExcel(org.springframework.web.multipart.MultipartFile file, Long currentUserId);

    /**
     * 生成成员导入模板
     * @return Excel模板文件字节数组
     */
    byte[] generateImportTemplate();
    
    /**
     * 获取联盟成员增长趋势数据
     * @param period 时间周期：month(月度), quarter(季度), year(年度)
     * @param limit 返回数据点数量
     * @return 趋势数据
     */
    List<java.util.Map<String, Object>> getMemberGrowthTrend(String period, Integer limit);
}
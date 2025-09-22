package com.indochina.platform.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.Student;

import java.util.List;
import java.util.Map;

/**
 * 留学生业务逻辑接口
 */
public interface StudentService extends BaseService<Student> {

    /**
     * 分页查询留学生
     * 
     * @param page 分页参数
     * @param name 姓名（模糊查询）
     * @param nationality 国籍
     * @param chineseLevel 中文水平
     * @param educationLevel 学历层次
     * @param status 简历状态
     * @param school 学校（模糊查询）
     * @param major 专业（模糊查询）
     * @param ownerOnly 是否只查询自己的数据
     * @param currentUserId 当前用户ID
     * @param maskSensitive 是否脱敏敏感信息
     * @return 分页结果
     */
    IPage<Student> getStudentPage(Page<Student> page, String name, String nationality, 
                                  String chineseLevel, String educationLevel, String status,
                                  String school, String major, Boolean ownerOnly, 
                                  Long currentUserId, Boolean maskSensitive);

    /**
     * 根据ID获取留学生详情
     * 
     * @param id 留学生ID
     * @param currentUserId 当前用户ID
     * @param maskSensitive 是否脱敏敏感信息
     * @return 留学生详情
     */
    Student getStudentById(Long id, Long currentUserId, Boolean maskSensitive);

    /**
     * 根据用户ID获取留学生信息
     * 
     * @param userId 用户ID
     * @param maskSensitive 是否脱敏敏感信息
     * @return 留学生信息
     */
    Student getStudentByUserId(Long userId, Boolean maskSensitive);

    /**
     * 创建留学生简历
     * 
     * @param student 留学生信息
     * @param currentUserId 当前用户ID
     * @return 创建结果
     */
    boolean createStudent(Student student, Long currentUserId);

    /**
     * 更新留学生信息
     * 
     * @param student 留学生信息
     * @param currentUserId 当前用户ID
     * @return 更新结果
     */
    boolean updateStudent(Student student, Long currentUserId);

    /**
     * 删除留学生信息
     * 
     * @param id 留学生ID
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean deleteStudent(Long id, Long currentUserId);

    /**
     * 批量删除留学生信息
     * 
     * @param ids 留学生ID列表
     * @param currentUserId 当前用户ID
     * @return 删除结果
     */
    boolean batchDeleteStudents(List<Long> ids, Long currentUserId);

    /**
     * 审核简历
     * 
     * @param id 留学生ID
     * @param status 审核状态（approved/rejected）
     * @param reviewNotes 审核意见
     * @param currentUserId 当前用户ID（审核人）
     * @return 审核结果
     */
    boolean reviewResume(Long id, String status, String reviewNotes, Long currentUserId);

    /**
     * 批量审核简历
     * 
     * @param ids 留学生ID列表
     * @param status 审核状态（approved/rejected）
     * @param reviewNotes 审核意见
     * @param currentUserId 当前用户ID（审核人）
     * @return 审核结果
     */
    boolean batchReviewResumes(List<Long> ids, String status, String reviewNotes, Long currentUserId);

    /**
     * 获取简历列表（用于审核）
     * 
     * @param page 分页参数
     * @param status 简历状态
     * @param currentUserId 当前用户ID
     * @return 简历列表
     */
    IPage<Student> getResumeList(Page<Student> page, String status, Long currentUserId);

    /**
     * 获取留学生统计数据
     * 
     * @param currentUserId 当前用户ID
     * @param ownerOnly 是否只统计自己的数据
     * @return 统计数据
     */
    Map<String, Object> getStatistics(Long currentUserId, Boolean ownerOnly);

    /**
     * 检查权限
     * 
     * @param studentId 留学生ID
     * @param currentUserId 当前用户ID
     * @return 是否有权限
     */
    boolean hasPermission(Long studentId, Long currentUserId);

    /**
     * 脱敏敏感信息
     * 
     * @param student 留学生信息
     * @param currentUserId 当前用户ID
     * @return 脱敏后的留学生信息
     */
    Student maskSensitiveInfo(Student student, Long currentUserId);

    /**
     * 导出Excel
     * 
     * @param name 姓名
     * @param nationality 国籍
     * @param chineseLevel 中文水平
     * @param educationLevel 学历层次
     * @param status 简历状态
     * @param school 学校
     * @param major 专业
     * @param ownerOnly 是否只导出自己的数据
     * @param currentUserId 当前用户ID
     * @param maskSensitive 是否脱敏敏感信息
     * @return Excel文件字节数组
     * @throws Exception 导出异常
     */
    byte[] exportToExcel(String name, String nationality, String chineseLevel, 
                        String educationLevel, String status, String school, String major,
                        Boolean ownerOnly, Long currentUserId, Boolean maskSensitive) throws Exception;

    /**
     * 从Excel导入
     * 
     * @param file Excel文件
     * @param currentUserId 当前用户ID
     * @return 导入结果
     * @throws Exception 导入异常
     */
    Map<String, Object> importFromExcel(org.springframework.web.multipart.MultipartFile file, Long currentUserId) throws Exception;

    /**
     * 生成导入模板
     * 
     * @return Excel模板文件字节数组
     * @throws Exception 生成异常
     */
    byte[] generateImportTemplate() throws Exception;
}
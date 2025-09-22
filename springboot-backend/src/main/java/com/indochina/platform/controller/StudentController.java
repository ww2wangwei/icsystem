package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.Student;
import com.indochina.platform.entity.SensitiveDataAccessLog;
import com.indochina.platform.security.SecurityUtils;
import com.indochina.platform.security.UserPrincipal;
import com.indochina.platform.service.StudentService;
import com.indochina.platform.service.SensitiveDataAccessLogService;
import com.indochina.platform.utils.DataDesensitizationUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

/**
 * 留学生管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Tag(name = "留学生管理", description = "留学生信息的增删改查、导入导出等管理功能")
public class StudentController {

    private final StudentService studentService;
    private final SensitiveDataAccessLogService sensitiveDataAccessLogService;
    private final DataDesensitizationUtils dataDesensitizationUtils;

    /**
     * 分页查询留学生
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询留学生", description = "支持按姓名、国籍等条件分页查询留学生信息")
    public R<IPage<Student>> getStudentPage(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "学生姓名") @RequestParam(required = false) String name,
            @Parameter(description = "国籍") @RequestParam(required = false) String nationality,
            @RequestParam(required = false) String chineseLevel,
            @RequestParam(required = false) String educationLevel,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String school,
            @RequestParam(required = false) String major,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive) {
        
        Page<Student> page = new Page<>(current, size);
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        IPage<Student> result = studentService.getStudentPage(
            page, name, nationality, chineseLevel, educationLevel, status,
            school, major, ownerOnly, currentUserId, maskSensitive
        );
        
        return R.success(result);
    }

    /**
     * 根据ID获取留学生详情
     */
    @GetMapping("/{id}")
    public R<Student> getStudentById(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive,
            HttpServletRequest request) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String username = SecurityUtils.getCurrentUsername();
        String userRole = SecurityUtils.getCurrentUserRole();
        
        Student student = studentService.getStudentById(id, currentUserId, maskSensitive);
        
        if (student == null) {
            return R.error("留学生信息不存在");
        }
        
        // 记录敏感信息访问日志
        if (!maskSensitive && dataDesensitizationUtils.hasSensitiveData(student)) {
            String accessResult = dataDesensitizationUtils.canViewFullSensitiveData(currentUserId, userRole, student.getCreateBy()) 
                    ? SensitiveDataAccessLog.AccessResult.SUCCESS.getCode() 
                    : SensitiveDataAccessLog.AccessResult.DENIED.getCode();
            
            sensitiveDataAccessLogService.logSensitiveDataAccess(
                    currentUserId,
                    username,
                    userRole,
                    "STUDENT",
                    id,
                    student.getCreateBy(),
                    "email,phone,expectedSalary",
                    SensitiveDataAccessLog.AccessType.VIEW.getCode(),
                    accessResult,
                    request,
                    "查看留学生详情"
            );
        }
        
        return R.success(student);
    }

    /**
     * 根据用户ID获取留学生信息（用于留学生用户查看自己的简历）
     */
    @GetMapping("/my-profile")
    @PreAuthorize("hasRole('STUDENT')")
    public R<Student> getMyProfile() {
        // 添加调试信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        log.info("[DEBUG] /my-profile - authentication: {}", authentication);
        log.info("[DEBUG] /my-profile - authorities: {}", authentication != null ? authentication.getAuthorities() : "null");
        log.info("[DEBUG] /my-profile - principal: {}", authentication != null ? authentication.getPrincipal() : "null");
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("[DEBUG] /my-profile - currentUserId: {}", currentUserId);
        
        // 获取当前用户信息
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            log.info("[DEBUG] /my-profile - userPrincipal.getUserType(): {}", userPrincipal.getUserType());
            log.info("[DEBUG] /my-profile - userPrincipal.getAuthorities(): {}", userPrincipal.getAuthorities());
        }
        
        Student student = studentService.getStudentByUserId(currentUserId, false);
        
        if (student == null) {
            return R.error("您还没有提交简历");
        }
        
        return R.success(student);
    }

    /**
     * 更新当前用户的个人简历
     */
    @PutMapping("/my-profile")
    @PreAuthorize("hasRole('STUDENT')")
    public R<Void> updateMyProfile(@Valid @RequestBody Student student) {
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            
            // 检查是否已有简历
            Student existingStudent = studentService.getStudentByUserId(currentUserId, false);
            log.info("Controller - 检查现有简历结果，用户ID: {}, 现有简历: {}", currentUserId, existingStudent != null ? "存在" : "不存在");
            if (existingStudent == null) {
                // 如果没有简历，创建新的
                student.setUserId(currentUserId);
                log.info("Controller - 准备创建新简历，用户ID: {}", currentUserId);
                boolean created = studentService.createStudent(student, currentUserId);
                log.info("Controller - 创建简历结果: {}, 用户ID: {}", created, currentUserId);
                if (created) {
                    log.info("Controller - 返回成功响应，用户ID: {}", currentUserId);
                    return R.success(null);
                } else {
                    log.error("Controller - 返回失败响应，用户ID: {}", currentUserId);
                    return R.error("简历创建失败");
                }
            } else {
                // 如果已有简历，更新现有的
                student.setId(existingStudent.getId());
                student.setUserId(currentUserId);
                boolean updated = studentService.updateStudent(student, currentUserId);
                if (updated) {
                    return R.success(null);
                } else {
                    return R.error("简历更新失败");
                }
            }
        } catch (Exception e) {
            log.error("更新个人简历失败", e);
            return R.error("更新简历失败：" + e.getMessage());
        }
    }

    /**
     * 创建留学生简历
     */
    @PostMapping
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "创建学生", description = "创建新的学生信息")
    public R<Void> createStudent(@Valid @RequestBody Student student) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        try {
            if (studentService.createStudent(student, currentUserId)) {
                return R.success(null);
            } else {
                return R.error("创建失败");
            }
        } catch (Exception e) {
            log.error("创建留学生简历失败", e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 更新留学生信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @studentService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> updateStudent(@PathVariable Long id, @Valid @RequestBody Student student) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        student.setId(id);
        
        try {
            if (studentService.updateStudent(student, currentUserId)) {
                return R.success(null);
            } else {
                return R.error("更新失败");
            }
        } catch (Exception e) {
            log.error("更新留学生信息失败", e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 删除留学生信息
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @studentService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> deleteStudent(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        try {
            if (studentService.deleteStudent(id, currentUserId)) {
                return R.success(null);
            } else {
                return R.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除留学生信息失败", e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 批量删除留学生信息
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchDeleteStudents(@RequestBody List<Long> ids) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        try {
            if (studentService.batchDeleteStudents(ids, currentUserId)) {
                return R.success(null);
            } else {
                return R.error("批量删除失败");
            }
        } catch (Exception e) {
            log.error("批量删除留学生信息失败", e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 审核简历
     */
    @PutMapping("/{id}/review")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> reviewResume(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String reviewNotes) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        try {
            if (studentService.reviewResume(id, status, reviewNotes, currentUserId)) {
                return R.success(null);
            } else {
                return R.error("审核失败");
            }
        } catch (Exception e) {
            log.error("审核简历失败", e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 批量审核简历
     */
    @PutMapping("/batch/review")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchReviewResumes(
            @RequestBody List<Long> ids,
            @RequestParam String status,
            @RequestParam(required = false) String reviewNotes) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        try {
            if (studentService.batchReviewResumes(ids, status, reviewNotes, currentUserId)) {
                return R.success(null);
            } else {
                return R.error("批量审核失败");
            }
        } catch (Exception e) {
            log.error("批量审核简历失败", e);
            return R.error(e.getMessage());
        }
    }

    /**
     * 获取简历列表（用于审核）
     */
    @GetMapping("/resumes")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<IPage<Student>> getResumeList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String status) {
        
        Page<Student> page = new Page<>(current, size);
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        IPage<Student> result = studentService.getResumeList(page, status, currentUserId);
        
        return R.success(result);
    }

    /**
     * 获取留学生统计数据
     */
    @GetMapping("/statistics")
    public R<Map<String, Object>> getStatistics(
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Map<String, Object> statistics = studentService.getStatistics(currentUserId, ownerOnly);
        
        return R.success(statistics);
    }

    /**
     * 检查权限
     */
    @GetMapping("/{id}/permission")
    public R<Boolean> checkPermission(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean hasPermission = studentService.hasPermission(id, currentUserId);
        
        return R.success(hasPermission);
    }

    /**
     * 导出Excel
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> exportStudents(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String nationality,
            @RequestParam(required = false) String chineseLevel,
            @RequestParam(required = false) String educationLevel,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String school,
            @RequestParam(required = false) String major,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive,
            HttpServletRequest request) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String username = SecurityUtils.getCurrentUsername();
        String userRole = SecurityUtils.getCurrentUserRole();
        
        try {
            byte[] excelData = studentService.exportToExcel(
                name, nationality, chineseLevel, educationLevel, status,
                school, major, ownerOnly, currentUserId, maskSensitive
            );
            
            // 记录敏感信息访问日志
            if (!maskSensitive) {
                sensitiveDataAccessLogService.logSensitiveDataAccess(
                        currentUserId,
                        username,
                        userRole,
                        "STUDENT",
                        null,
                        null,
                        "email,phone,expectedSalary",
                        SensitiveDataAccessLog.AccessType.EXPORT.getCode(),
                        SensitiveDataAccessLog.AccessResult.SUCCESS.getCode(),
                        request,
                        "导出留学生信息Excel"
                );
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "students_" + System.currentTimeMillis() + ".xlsx");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
                    
        } catch (Exception e) {
            log.error("导出留学生信息Excel失败", e);
            
            // 记录失败日志
            if (!maskSensitive) {
                sensitiveDataAccessLogService.logSensitiveDataAccess(
                        currentUserId,
                        username,
                        userRole,
                        "STUDENT",
                        null,
                        null,
                        "email,phone,expectedSalary",
                        SensitiveDataAccessLog.AccessType.EXPORT.getCode(),
                        SensitiveDataAccessLog.AccessResult.ERROR.getCode(),
                        request,
                        "导出留学生信息Excel失败: " + e.getMessage()
                );
            }
            
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 从Excel导入
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Map<String, Object>> importStudents(@RequestParam("file") MultipartFile file) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        try {
            if (file.isEmpty()) {
                return R.error("文件不能为空");
            }
            
            String fileName = file.getOriginalFilename();
            if (fileName == null || !fileName.toLowerCase().endsWith(".xlsx")) {
                return R.error("请上传Excel文件(.xlsx格式)");
            }
            
            Map<String, Object> result = studentService.importFromExcel(file, currentUserId);
            
            return R.success(result);
            
        } catch (Exception e) {
            log.error("导入留学生信息失败", e);
            return R.error("导入失败: " + e.getMessage());
        }
    }

    /**
     * 下载导入模板
     */
    @GetMapping("/template")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> downloadTemplate() {
        try {
            byte[] templateData = studentService.generateImportTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "student_import_template.xlsx");
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(templateData);
                    
        } catch (Exception e) {
            log.error("生成留学生导入模板失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
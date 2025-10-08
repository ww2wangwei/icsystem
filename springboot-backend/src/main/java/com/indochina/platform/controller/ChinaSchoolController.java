package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.ChinaSchool;
import com.indochina.platform.entity.SensitiveDataAccessLog;
import com.indochina.platform.security.SecurityUtils;
import com.indochina.platform.service.ChinaSchoolService;
import com.indochina.platform.service.SensitiveDataAccessLogService;
import com.indochina.platform.utils.DataDesensitizationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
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
 * 中国高校管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/schools/china")
@RequiredArgsConstructor
public class ChinaSchoolController {

    private final ChinaSchoolService chinaSchoolService;
    private final SensitiveDataAccessLogService sensitiveDataAccessLogService;
    private final DataDesensitizationUtils dataDesensitizationUtils;

    @GetMapping("/page")
    public R<IPage<ChinaSchool>> getSchoolPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String allianceStatus,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive) {
        
        Page<ChinaSchool> page = new Page<>(current, size);
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        IPage<ChinaSchool> result = chinaSchoolService.getSchoolPage(
            page, name, level, type, province, city, allianceStatus, 
            ownerOnly, currentUserId, maskSensitive
        );
        
        return R.success(result);
    }

    /**
     * 获取当前用户的学校ID
     * 只返回当前用户拥有的学校ID，不返回完整的学校信息
     */
    @GetMapping("/my-school-id")
    @PreAuthorize("hasRole('CHINA_UNIVERSITY')")
    public R<Long> getMySchoolId() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        // 查询当前用户拥有的学校
        Page<ChinaSchool> page = new Page<>(1, 1);
        IPage<ChinaSchool> result = chinaSchoolService.getSchoolPage(
            page, null, null, null, null, null, null, 
            true, currentUserId, true // ownerOnly=true 只查询自己的数据
        );
        
        if (result.getRecords().isEmpty()) {
            return R.error("您还没有创建学校信息");
        }
        
        // 只返回第一个学校的ID（通常一个用户只有一个学校）
        Long schoolId = result.getRecords().get(0).getId();
        log.info("用户{}查询自己的学校ID: {}", currentUserId, schoolId);
        
        return R.success(schoolId);
    }

    @GetMapping("/{id}")
    public R<ChinaSchool> getSchoolById(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive,
            HttpServletRequest request) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String username = SecurityUtils.getCurrentUsername();
        String userRole = SecurityUtils.getCurrentUserRole();
        
        ChinaSchool school = chinaSchoolService.getSchoolById(id, currentUserId, maskSensitive);
        
        if (school == null) {
            return R.error("高校不存在");
        }
        
        // 记录敏感信息访问日志
        if (!maskSensitive && dataDesensitizationUtils.hasSensitiveData(school)) {
            String accessResult = dataDesensitizationUtils.canViewFullSensitiveData(currentUserId, userRole, school.getCreateBy()) 
                    ? SensitiveDataAccessLog.AccessResult.SUCCESS.getCode() 
                    : SensitiveDataAccessLog.AccessResult.DENIED.getCode();
            
            sensitiveDataAccessLogService.logSensitiveDataAccess(
                    currentUserId,
                    username,
                    userRole,
                    SensitiveDataAccessLog.DataType.CHINA_SCHOOL.getCode(),
                    id,
                    school.getCreateBy(),
                    "contactName,contactPhone,contactEmail,contactPosition,contactAddress",
                    SensitiveDataAccessLog.AccessType.VIEW.getCode(),
                    accessResult,
                    request,
                    "查看中国高校详情"
            );
        }
        
        return R.success(school);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> createSchool(@Valid @RequestBody ChinaSchool school) {
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            log.info("Controller - 获取到的当前用户ID: {}", currentUserId);
            boolean success = chinaSchoolService.createSchool(school, currentUserId);
            if (success) {
                return R.success(null);
            } else {
                return R.failed("创建失败");
            }
        } catch (Exception e) {
            log.error("创建中国高校失败", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * 前台用户创建学校信息
     * 要求用户必须具有UNIVERSITY角色
     */
    @PostMapping("/frontend")
    @PreAuthorize("hasRole('UNIVERSITY')")
    public R<Void> createSchoolByFrontendUser(@Valid @RequestBody ChinaSchool school) {
        try {
            // 获取当前登录用户ID
            Long currentUserId = SecurityUtils.getCurrentUserId();
            if (currentUserId == null) {
                return R.error("用户未登录，无法创建学校信息");
            }
            
            log.info("当前登录用户ID: {}", currentUserId);
            
            // 调用service层方法创建学校
            boolean success = chinaSchoolService.createSchoolForFrontend(school, currentUserId);
            if (success) {
                return R.success(null, "学校信息创建成功");
            } else {
                return R.error("创建学校信息失败");
            }
        } catch (Exception e) {
            log.error("创建学校信息失败", e);
            return R.error("创建学校信息失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @chinaSchoolService.hasPermission(#id, T(com.indochina.platform.security.SecurityUtils).getCurrentUserId())")
    public R<Void> updateSchool(@PathVariable Long id, @Valid @RequestBody ChinaSchool school) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        school.setId(id);
        boolean success = chinaSchoolService.updateSchool(school, currentUserId);
        
        if (success) {
            log.info("用户{}更新中国高校成功，高校ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}更新中国高校失败，高校ID：{}", currentUserId, id);
            return R.failed("更新高校失败");
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @chinaSchoolService.hasPermission(#id, T(com.indochina.platform.security.SecurityUtils).getCurrentUserId())")
    public R<Void> deleteSchool(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = chinaSchoolService.deleteSchool(id, currentUserId);
        
        if (success) {
            log.info("用户{}删除中国高校成功，高校ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}删除中国高校失败，高校ID：{}", currentUserId, id);
            return R.failed("删除高校失败");
        }
    }

    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchDeleteSchools(@RequestBody List<Long> ids) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = chinaSchoolService.batchDeleteSchools(ids, currentUserId);
        
        if (success) {
            log.info("用户{}批量删除中国高校成功，数量：{}", currentUserId, ids.size());
            return R.success(null);
        } else {
            log.error("用户{}批量删除中国高校失败，ID列表：{}", currentUserId, ids);
            return R.failed("批量删除高校失败");
        }
    }

    @PutMapping("/{id}/transfer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @chinaSchoolService.hasPermission(#id, T(com.indochina.platform.security.SecurityUtils).getCurrentUserId())")
    public R<Void> transferOwnership(
            @PathVariable Long id,
            @RequestParam Long newOwnerId) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = chinaSchoolService.transferOwnership(id, newOwnerId, currentUserId);
        
        if (success) {
            log.info("用户{}转移高校{}所有权给用户{}成功", currentUserId, id, newOwnerId);
            return R.success(null);
        } else {
            log.error("用户{}转移高校{}所有权给用户{}失败", currentUserId, id, newOwnerId);
            return R.failed("转移所有权失败");
        }
    }

    @PutMapping("/{id}/alliance-status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> updateAllianceStatus(
            @PathVariable Long id,
            @RequestParam String allianceStatus) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = chinaSchoolService.updateAllianceStatus(id, allianceStatus, currentUserId);
        
        if (success) {
            log.info("用户{}更新高校{}入盟状态为{}成功", currentUserId, id, allianceStatus);
            return R.success(null);
        } else {
            log.error("用户{}更新高校{}入盟状态为{}失败", currentUserId, id, allianceStatus);
            return R.failed("更新入盟状态失败");
        }
    }

    @PutMapping("/batch/alliance-status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchUpdateAllianceStatus(
            @RequestBody List<Long> ids,
            @RequestParam String allianceStatus) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = chinaSchoolService.batchUpdateAllianceStatus(ids, allianceStatus, currentUserId);
        
        if (success) {
            log.info("用户{}批量更新{}所高校入盟状态为{}成功", currentUserId, ids.size(), allianceStatus);
            return R.success(null);
        } else {
            log.error("用户{}批量更新高校入盟状态失败，ID列表：{}", currentUserId, ids);
            return R.failed("批量更新入盟状态失败");
        }
    }

    @GetMapping("/statistics")
    public R<Object> getStatistics(
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Object statistics = chinaSchoolService.getStatistics(currentUserId, ownerOnly);
        
        return R.success(statistics);
    }

    @GetMapping("/{id}/permission")
    public R<Boolean> checkPermission(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean hasPermission = chinaSchoolService.hasPermission(id, currentUserId);
        
        return R.success(hasPermission);
    }

    /**
     * 导出中国高校数据到Excel
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> exportSchools(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String allianceStatus,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive,
            HttpServletRequest request) {
        
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            String username = SecurityUtils.getCurrentUsername();
            String userRole = SecurityUtils.getCurrentUserRole();
            
            byte[] excelData = chinaSchoolService.exportToExcel(
                name, level, type, province, city, allianceStatus, 
                ownerOnly, currentUserId, maskSensitive
            );
            
            // 记录敏感信息访问日志（如果导出包含敏感信息）
            if (!maskSensitive) {
                String accessResult = dataDesensitizationUtils.canViewFullSensitiveData(currentUserId, userRole, null)
                        ? SensitiveDataAccessLog.AccessResult.SUCCESS.getCode()
                        : SensitiveDataAccessLog.AccessResult.DENIED.getCode();
                
                sensitiveDataAccessLogService.logSensitiveDataAccess(
                        currentUserId,
                        username,
                        userRole,
                        SensitiveDataAccessLog.DataType.CHINA_SCHOOL.getCode(),
                        null, // 批量导出，没有特定的数据ID
                        null,
                        "contactName,contactPhone,contactEmail,contactPosition,contactAddress",
                        SensitiveDataAccessLog.AccessType.EXPORT.getCode(),
                        accessResult,
                        request,
                        "导出中国高校数据（包含敏感信息）"
                );
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "china_schools_" + 
                System.currentTimeMillis() + ".xlsx");
            
            log.info("用户{}导出中国高校数据成功，脱敏模式：{}", currentUserId, maskSensitive);
            return ResponseEntity.ok().headers(headers).body(excelData);
            
        } catch (Exception e) {
            log.error("导出中国高校数据失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 从Excel导入中国高校数据
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Map<String, Object>> importSchools(@RequestParam("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            return R.failed("请选择要导入的文件");
        }
        
        if (!file.getOriginalFilename().toLowerCase().endsWith(".xlsx") && 
            !file.getOriginalFilename().toLowerCase().endsWith(".xls")) {
            return R.failed("请上传Excel格式文件(.xlsx或.xls)");
        }
        
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            
            Map<String, Object> result = chinaSchoolService.importFromExcel(file, currentUserId);
            
            log.info("用户{}导入中国高校数据完成，结果：{}", currentUserId, result);
            return R.success(result);
            
        } catch (Exception e) {
            log.error("导入中国高校数据失败", e);
            return R.failed("导入失败：" + e.getMessage());
        }
    }

    /**
     * 下载中国高校导入模板
     */
    @GetMapping("/template")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> downloadTemplate() {
        
        try {
            byte[] templateData = chinaSchoolService.generateImportTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "china_schools_template.xlsx");
            
            return ResponseEntity.ok().headers(headers).body(templateData);
            
        } catch (Exception e) {
            log.error("生成中国高校导入模板失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
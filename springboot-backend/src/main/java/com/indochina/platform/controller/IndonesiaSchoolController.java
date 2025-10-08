package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.IndonesiaSchool;
import com.indochina.platform.entity.SensitiveDataAccessLog;
import com.indochina.platform.service.IndonesiaSchoolService;
import com.indochina.platform.service.SensitiveDataAccessLogService;
import com.indochina.platform.security.SecurityUtils;
import com.indochina.platform.utils.DataDesensitizationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 印尼高校管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/schools/indonesia")
@RequiredArgsConstructor
public class IndonesiaSchoolController {

    private final IndonesiaSchoolService indonesiaSchoolService;
    private final SensitiveDataAccessLogService sensitiveDataAccessLogService;
    private final DataDesensitizationUtils dataDesensitizationUtils;

    /**
     * 获取所有印尼高校列表
     */
    @GetMapping
    public R<List<IndonesiaSchool>> getAllSchools(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String schoolNature,
            @RequestParam(required = false) String cooperationNeeds,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String allianceStatus,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        List<IndonesiaSchool> result = indonesiaSchoolService.getAllSchools(
            name, schoolNature, cooperationNeeds, location, allianceStatus,
            ownerOnly, currentUserId, maskSensitive
        );
        
        return R.success(result);
    }

    @GetMapping("/page")
    public R<IPage<IndonesiaSchool>> getSchoolPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String schoolNature,
            @RequestParam(required = false) String cooperationNeeds,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String allianceStatus,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive) {
        
        Page<IndonesiaSchool> page = new Page<>(current, size);
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        IPage<IndonesiaSchool> result = indonesiaSchoolService.getSchoolPage(
            page, name, schoolNature, cooperationNeeds, location, allianceStatus,
            ownerOnly, currentUserId, maskSensitive
        );
        
        return R.success(result);
    }

    @GetMapping("/{id}")
    public R<IndonesiaSchool> getSchoolById(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive,
            HttpServletRequest request) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String username = SecurityUtils.getCurrentUsername();
        String userRole = SecurityUtils.getCurrentUserRole();
        
        IndonesiaSchool school = indonesiaSchoolService.getSchoolById(id, currentUserId, maskSensitive);
        
        if (school == null) {
            return R.error("印尼高校不存在");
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
                    SensitiveDataAccessLog.DataType.INDONESIA_SCHOOL.getCode(),
                    id,
                    school.getCreateBy(),
                    "contactName,contactPhone,contactEmail,contactPosition,contactAddress",
                    SensitiveDataAccessLog.AccessType.VIEW.getCode(),
                    accessResult,
                    request,
                    "查看印尼高校详情"
            );
        }
        
        return R.success(school);
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public R<Void> createSchool(@Valid @RequestBody IndonesiaSchool school) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        // 添加调试日志，查看接收到的数据
        log.info("接收到创建印尼高校请求，用户ID：{}，高校名称：{}", currentUserId, school.getName());
        log.info("Logo URL: {}", school.getLogoUrl());
        log.info("Photos: {}", school.getPhotos());
        log.info("完整学校数据: {}", school);
        
        boolean success = indonesiaSchoolService.createSchool(school, currentUserId);
        
        if (success) {
            log.info("用户{}创建印尼高校成功，高校名称：{}", currentUserId, school.getName());
            return R.success(null);
        } else {
            log.error("用户{}创建印尼高校失败，高校名称：{}", currentUserId, school.getName());
            return R.failed("创建高校失败");
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @indonesiaSchoolService.hasPermission(#id, T(com.indochina.platform.security.SecurityUtils).getCurrentUserId())")
    public R<Void> updateSchool(@PathVariable Long id, @Valid @RequestBody IndonesiaSchool school) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        // 添加调试日志：查看收到的更新数据
        log.info("接收到更新印尼高校请求，用户ID：{}，高校ID：{}", currentUserId, id);
        log.info("高校名称: {}", school.getName());
        log.info("Logo URL: {}", school.getLogoUrl());
        log.info("Photos: {}", school.getPhotos());
        log.info("Website: {}", school.getWebsite());
        log.info("SchoolNature: {}", school.getSchoolNature());
        log.info("CooperationNeeds: {}", school.getCooperationNeeds());
        log.info("完整学校数据: {}", school);
        
        school.setId(id);
        boolean success = indonesiaSchoolService.updateSchool(school, currentUserId);
        
        if (success) {
            log.info("用户{}更新印尼高校成功，高校ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}更新印尼高校失败，高校ID：{}", currentUserId, id);
            return R.failed("更新高校失败");
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @indonesiaSchoolService.hasPermission(#id, T(com.indochina.platform.security.SecurityUtils).getCurrentUserId())")
    public R<Void> deleteSchool(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = indonesiaSchoolService.deleteSchool(id, currentUserId);
        
        if (success) {
            log.info("用户{}删除印尼高校成功，高校ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}删除印尼高校失败，高校ID：{}", currentUserId, id);
            return R.failed("删除高校失败");
        }
    }

    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchDeleteSchools(@RequestBody List<Long> ids) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = indonesiaSchoolService.batchDeleteSchools(ids, currentUserId);
        
        if (success) {
            log.info("用户{}批量删除印尼高校成功，数量：{}", currentUserId, ids.size());
            return R.success(null);
        } else {
            log.error("用户{}批量删除印尼高校失败，ID列表：{}", currentUserId, ids);
            return R.failed("批量删除高校失败");
        }
    }

    @PutMapping("/{id}/transfer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @indonesiaSchoolService.hasPermission(#id, T(com.indochina.platform.security.SecurityUtils).getCurrentUserId())")
    public R<Void> transferOwnership(
            @PathVariable Long id,
            @RequestParam Long newOwnerId) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = indonesiaSchoolService.transferOwnership(id, newOwnerId, currentUserId);
        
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
        
        boolean success = indonesiaSchoolService.updateAllianceStatus(id, allianceStatus, currentUserId);
        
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
        
        boolean success = indonesiaSchoolService.batchUpdateAllianceStatus(ids, allianceStatus, currentUserId);
        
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
        Object statistics = indonesiaSchoolService.getStatistics(currentUserId, ownerOnly);
        
        return R.success(statistics);
    }

    @GetMapping("/{id}/permission")
    public R<Boolean> checkPermission(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean hasPermission = indonesiaSchoolService.hasPermission(id, currentUserId);
        
        return R.success(hasPermission);
    }

    @GetMapping("/enums/school-nature")
    public R<List<Map<String, String>>> getSchoolNatureEnums() {
        List<Map<String, String>> enums = List.of(
            Map.of("code", "national_undergraduate", "description", "国立本科"),
            Map.of("code", "private_undergraduate", "description", "私立本科"),
            Map.of("code", "national_polytechnic", "description", "国立理工"),
            Map.of("code", "private_polytechnic", "description", "私立理工")
        );
        return R.success(enums);
    }

    @GetMapping("/enums/cooperation-needs")
    public R<List<Map<String, String>>> getCooperationNeedsEnums() {
        List<Map<String, String>> enums = List.of(
            Map.of("code", "overseas_training_room", "description", "海外实训室共建"),
            Map.of("code", "talent_training", "description", "人才联合培养"),
            Map.of("code", "international_competition", "description", "国际技能比赛"),
            Map.of("code", "faculty_exchange", "description", "师资交流"),
            Map.of("code", "student_skills", "description", "学生技能"),
            Map.of("code", "comprehensive_project", "description", "综合项目"),
            Map.of("code", "other", "description", "其他")
        );
        return R.success(enums);
    }

    @GetMapping("/enums/location")
    public R<List<Map<String, String>>> getLocationEnums() {
        List<Map<String, String>> enums = List.of(
            Map.of("code", "java", "description", "爪哇岛"),
            Map.of("code", "sumatra", "description", "苏门答腊岛"),
            Map.of("code", "kalimantan", "description", "加里曼丹岛"),
            Map.of("code", "sulawesi", "description", "苏拉威西岛"),
            Map.of("code", "papua", "description", "巴布亚岛"),
            Map.of("code", "bali", "description", "巴厘岛"),
            Map.of("code", "other", "description", "其他")
        );
        return R.success(enums);
    }

    /**
     * 导出印尼高校数据到Excel
     * @param name 高校名称（模糊查询）
     * @param schoolNature 学校性质
     * @param location 地理位置
     * @param allianceStatus 入盟状态
     * @param ownerOnly 是否只查看自己创建的
     * @param maskSensitive 是否脱敏敏感信息
     * @param request HTTP请求对象
     * @return Excel文件
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or hasRole('USER')")
    public ResponseEntity<byte[]> exportSchools(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String schoolNature,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String allianceStatus,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive,
            HttpServletRequest request) {
        
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            String username = SecurityUtils.getCurrentUsername();
            String userRole = SecurityUtils.getCurrentUserRole();
            
            // 构建查询条件
            Map<String, Object> queryParams = new HashMap<>();
            queryParams.put("name", name != null ? name : "");
            queryParams.put("schoolNature", schoolNature != null ? schoolNature : "");
            queryParams.put("location", location != null ? location : "");
            queryParams.put("allianceStatus", allianceStatus != null ? allianceStatus : "");
            queryParams.put("ownerOnly", ownerOnly);
            queryParams.put("currentUserId", currentUserId);
            queryParams.put("maskSensitive", maskSensitive);
            
            byte[] excelData = indonesiaSchoolService.exportToExcel(queryParams, maskSensitive);
            
            // 记录敏感信息访问日志（如果导出包含敏感信息）
            if (!maskSensitive) {
                String accessResult = dataDesensitizationUtils.canViewFullSensitiveData(currentUserId, userRole, null)
                        ? SensitiveDataAccessLog.AccessResult.SUCCESS.getCode()
                        : SensitiveDataAccessLog.AccessResult.DENIED.getCode();
                
                sensitiveDataAccessLogService.logSensitiveDataAccess(
                        currentUserId,
                        username,
                        userRole,
                        SensitiveDataAccessLog.DataType.INDONESIA_SCHOOL.getCode(),
                        null, // 批量导出，没有特定的数据ID
                        null,
                        "contactName,contactPhone,contactEmail,contactPosition,contactAddress",
                        SensitiveDataAccessLog.AccessType.EXPORT.getCode(),
                        accessResult,
                        request,
                        "导出印尼高校数据（包含敏感信息）"
                );
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "indonesia_schools_export.xlsx");
            
            log.info("用户{}导出印尼高校数据成功，脱敏模式：{}", currentUserId, maskSensitive);
            return ResponseEntity.ok().headers(headers).body(excelData);
            
        } catch (Exception e) {
            log.error("导出印尼高校数据失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 从Excel导入印尼高校数据
     * @param file Excel文件
     * @return 导入结果
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Map<String, Object>> importSchools(@RequestParam("file") MultipartFile file) {
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            
            // 验证文件类型
            if (file.isEmpty()) {
                return R.error("请选择要导入的文件");
            }
            
            String fileName = file.getOriginalFilename();
            if (fileName == null || (!fileName.endsWith(".xlsx") && !fileName.endsWith(".xls"))) {
                return R.error("请上传Excel格式文件（.xlsx或.xls）");
            }
            
            Map<String, Object> result = indonesiaSchoolService.importFromExcel(file, currentUserId);
            
            log.info("用户{}导入印尼高校数据，结果：{}", currentUserId, result);
            return R.success(result);
            
        } catch (Exception e) {
            log.error("导入印尼高校数据失败", e);
            return R.error("导入失败：" + e.getMessage());
        }
    }

    /**
     * 下载印尼高校导入模板
     * @return Excel模板文件
     */
    @GetMapping("/import/template")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> downloadTemplate() {
        try {
            byte[] templateData = indonesiaSchoolService.generateImportTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "indonesia_schools_import_template.xlsx");
            
            log.info("下载印尼高校导入模板成功");
            return ResponseEntity.ok().headers(headers).body(templateData);
            
        } catch (Exception e) {
            log.error("生成印尼高校导入模板失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.IndustryEducationAlliance;
import com.indochina.platform.entity.SensitiveDataAccessLog;
import com.indochina.platform.security.SecurityUtils;
import com.indochina.platform.service.IndustryEducationAllianceService;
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
 * 产教联盟管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/alliances")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"}, allowCredentials = "true")
@RequiredArgsConstructor
public class IndustryEducationAllianceController {

    private final IndustryEducationAllianceService allianceService;
    private final SensitiveDataAccessLogService sensitiveDataAccessLogService;
    private final DataDesensitizationUtils dataDesensitizationUtils;

    /**
     * 分页查询产教联盟列表
     */
    @GetMapping("/page")
    public R<IPage<IndustryEducationAlliance>> getAlliancePage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String allianceType,
            @RequestParam(required = false) String allianceScale,
            @RequestParam(required = false) String mainField,
            @RequestParam(required = false) String allianceStatus,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly) {
        
        Page<IndustryEducationAlliance> page = new Page<>(current, size);
        // 允许匿名访问，如果没有登录用户则传入null
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 忽略异常，允许匿名访问
            log.debug("匿名用户访问联盟列表接口");
        }
        
        IPage<IndustryEducationAlliance> result = allianceService.getAlliancePage(
            page, name, allianceType, allianceScale, mainField, allianceStatus, 
            ownerOnly, currentUserId
        );
        
        return R.success(result);
    }

    /**
     * 根据ID获取产教联盟详情
     */
    @GetMapping("/{id}")
    public R<IndustryEducationAlliance> getAllianceById(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        // 允许匿名访问，如果没有登录用户则传入null
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 忽略异常，允许匿名访问
            log.debug("匿名用户访问联盟详情接口");
        }
        
        IndustryEducationAlliance alliance = allianceService.getAllianceById(id, currentUserId);
        
        if (alliance == null) {
            return R.error("产教联盟不存在");
        }
        
        return R.success(alliance);
    }

    /**
     * 创建产教联盟
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or hasRole('COMPANY') or hasRole('UNIVERSITY')")
    public R<Void> createAlliance(@Valid @RequestBody IndustryEducationAlliance alliance) {
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            log.info("Controller - 获取到的当前用户ID: {}", currentUserId);
            boolean success = allianceService.createAlliance(alliance, currentUserId);
            if (success) {
                return R.success(null);
            } else {
                return R.failed("创建失败");
            }
        } catch (Exception e) {
            log.error("创建产教联盟失败", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * 更新产教联盟信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @industryEducationAllianceService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> updateAlliance(@PathVariable Long id, @Valid @RequestBody IndustryEducationAlliance alliance) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        alliance.setId(id);
        boolean success = allianceService.updateAlliance(alliance, currentUserId);
        
        if (success) {
            log.info("用户{}更新产教联盟成功，联盟ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}更新产教联盟失败，联盟ID：{}", currentUserId, id);
            return R.failed("更新产教联盟失败");
        }
    }

    /**
     * 删除产教联盟
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @industryEducationAllianceService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> deleteAlliance(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = allianceService.deleteAlliance(id, currentUserId);
        
        if (success) {
            log.info("用户{}删除产教联盟成功，联盟ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}删除产教联盟失败，联盟ID：{}", currentUserId, id);
            return R.failed("删除产教联盟失败");
        }
    }

    /**
     * 批量删除产教联盟
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchDeleteAlliances(@RequestBody List<Long> ids) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = allianceService.batchDeleteAlliances(ids, currentUserId);
        
        if (success) {
            log.info("用户{}批量删除产教联盟成功，数量：{}", currentUserId, ids.size());
            return R.success(null);
        } else {
            log.error("用户{}批量删除产教联盟失败，ID列表：{}", currentUserId, ids);
            return R.failed("批量删除产教联盟失败");
        }
    }

    /**
     * 转移产教联盟所有权
     */
    @PutMapping("/{id}/transfer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @industryEducationAllianceService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> transferOwnership(
            @PathVariable Long id,
            @RequestParam Long newOwnerId) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = allianceService.transferOwnership(id, newOwnerId, currentUserId);
        
        if (success) {
            log.info("用户{}转移产教联盟{}所有权给用户{}成功", currentUserId, id, newOwnerId);
            return R.success(null);
        } else {
            log.error("用户{}转移产教联盟{}所有权给用户{}失败", currentUserId, id, newOwnerId);
            return R.failed("转移所有权失败");
        }
    }

    /**
     * 更新产教联盟状态
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> updateAllianceStatus(
            @PathVariable Long id,
            @RequestParam String allianceStatus) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = allianceService.updateAllianceStatus(id, allianceStatus, currentUserId);
        
        if (success) {
            log.info("用户{}更新产教联盟{}状态为{}成功", currentUserId, id, allianceStatus);
            return R.success(null);
        } else {
            log.error("用户{}更新产教联盟{}状态为{}失败", currentUserId, id, allianceStatus);
            return R.failed("更新联盟状态失败");
        }
    }

    /**
     * 批量更新产教联盟状态
     */
    @PutMapping("/batch/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchUpdateAllianceStatus(
            @RequestBody List<Long> ids,
            @RequestParam String allianceStatus) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = allianceService.batchUpdateAllianceStatus(ids, allianceStatus, currentUserId);
        
        if (success) {
            log.info("用户{}批量更新{}个产教联盟状态为{}成功", currentUserId, ids.size(), allianceStatus);
            return R.success(null);
        } else {
            log.error("用户{}批量更新产教联盟状态失败，ID列表：{}", currentUserId, ids);
            return R.failed("批量更新联盟状态失败");
        }
    }

    /**
     * 获取产教联盟统计信息
     */
    @GetMapping("/statistics")
    public R<Object> getStatistics(
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly) {
        
        // 允许匿名访问，如果没有登录用户则传入null
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 忽略异常，允许匿名访问
            log.debug("匿名用户访问统计信息接口");
        }
        
        Object statistics = allianceService.getStatistics(currentUserId, ownerOnly);
        
        return R.success(statistics);
    }

    /**
     * 检查产教联盟权限
     */
    @GetMapping("/{id}/permission")
    public R<Boolean> checkPermission(@PathVariable Long id) {
        // 允许匿名访问，如果没有登录用户则传入null
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 忽略异常，允许匿名访问
            log.debug("匿名用户检查权限");
        }
        
        boolean hasPermission = allianceService.hasPermission(id, currentUserId);
        
        return R.success(hasPermission);
    }

    /**
     * 导出产教联盟数据到Excel
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> exportAlliances(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String allianceType,
            @RequestParam(required = false) String allianceScale,
            @RequestParam(required = false) String mainField,
            @RequestParam(required = false) String allianceStatus,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly,
            HttpServletRequest request) {
        
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            String username = SecurityUtils.getCurrentUsername();
            String userRole = SecurityUtils.getCurrentUserRole();
            
            Map<String, Object> queryParams = Map.of(
                "name", name != null ? name : "",
                "allianceType", allianceType != null ? allianceType : "",
                "allianceScale", allianceScale != null ? allianceScale : "",
                "mainField", mainField != null ? mainField : "",
                "allianceStatus", allianceStatus != null ? allianceStatus : "",
                "ownerOnly", ownerOnly,
                "currentUserId", currentUserId
            );
            
            byte[] excelData = allianceService.exportToExcel(queryParams);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "alliances_" + 
                System.currentTimeMillis() + ".xlsx");
            
            log.info("用户{}导出产教联盟数据成功", currentUserId);
            return ResponseEntity.ok().headers(headers).body(excelData);
            
        } catch (Exception e) {
            log.error("导出产教联盟数据失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 从Excel导入产教联盟数据
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Map<String, Object>> importAlliances(@RequestParam("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            return R.failed("请选择要导入的文件");
        }
        
        if (!file.getOriginalFilename().toLowerCase().endsWith(".xlsx") && 
            !file.getOriginalFilename().toLowerCase().endsWith(".xls")) {
            return R.failed("请上传Excel格式文件(.xlsx或.xls)");
        }
        
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            
            Map<String, Object> result = allianceService.importFromExcel(file, currentUserId);
            
            log.info("用户{}导入产教联盟数据完成，结果：{}", currentUserId, result);
            return R.success(result);
            
        } catch (Exception e) {
            log.error("导入产教联盟数据失败", e);
            return R.failed("导入失败：" + e.getMessage());
        }
    }

    /**
     * 下载产教联盟导入模板
     */
    @GetMapping("/template")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> downloadTemplate() {
        
        try {
            byte[] templateData = allianceService.generateImportTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "alliances_template.xlsx");
            
            return ResponseEntity.ok().headers(headers).body(templateData);
            
        } catch (Exception e) {
            log.error("生成产教联盟导入模板失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
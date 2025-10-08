package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.Company;
import com.indochina.platform.entity.SensitiveDataAccessLog;
import com.indochina.platform.security.SecurityUtils;
import com.indochina.platform.service.CompanyService;
import com.indochina.platform.service.SensitiveDataAccessLogService;
import com.indochina.platform.utils.DataDesensitizationUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 * 企业管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
@Tag(name = "企业管理", description = "企业信息的增删改查、导入导出等管理功能")
public class CompanyController {

    private final CompanyService companyService;
    private final SensitiveDataAccessLogService sensitiveDataAccessLogService;
    private final DataDesensitizationUtils dataDesensitizationUtils;

    /**
     * 分页查询企业列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询企业列表", description = "支持按企业名称、性质、行业类型等条件分页查询企业信息")
    public R<IPage<Company>> getCompanyPage(
            @Parameter(description = "当前页码", example = "1") @RequestParam(defaultValue = "1") Long current,
            @Parameter(description = "每页大小", example = "10") @RequestParam(defaultValue = "10") Long size,
            @Parameter(description = "企业名称") @RequestParam(required = false) String name,
            @Parameter(description = "企业性质") @RequestParam(required = false) String companyNature,
            @Parameter(description = "行业类型") @RequestParam(required = false) String industryType,
            @Parameter(description = "城市") @RequestParam(required = false) String city,
            @Parameter(description = "联盟状态") @RequestParam(required = false) String allianceStatus,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive) {
        
        Page<Company> page = new Page<>(current, size);
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        IPage<Company> result = companyService.getCompanyPage(
            page, name, companyNature, industryType, city, allianceStatus, 
            ownerOnly, currentUserId, maskSensitive
        );
        
        return R.success(result);
    }

    /**
     * 根据ID获取企业详情
     */
    @GetMapping("/{id}")
    public R<Company> getCompanyById(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive,
            HttpServletRequest request) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String username = SecurityUtils.getCurrentUsername();
        String userRole = SecurityUtils.getCurrentUserRole();
        
        Company company = companyService.getCompanyById(id, currentUserId, maskSensitive);
        
        if (company == null) {
            return R.error("企业不存在");
        }
        
        // 记录敏感信息访问日志
        if (!maskSensitive && dataDesensitizationUtils.hasSensitiveData(company)) {
            String accessResult = dataDesensitizationUtils.canViewFullSensitiveData(currentUserId, userRole, company.getCreateBy()) 
                    ? SensitiveDataAccessLog.AccessResult.SUCCESS.getCode() 
                    : SensitiveDataAccessLog.AccessResult.DENIED.getCode();
            
            sensitiveDataAccessLogService.logSensitiveDataAccess(
                    currentUserId,
                    username,
                    userRole,
                    "COMPANY", // 企业数据类型
                    id,
                    company.getCreateBy(),
                    "contactPerson,contactPhone,contactEmail",
                    SensitiveDataAccessLog.AccessType.VIEW.getCode(),
                    accessResult,
                    request,
                    "查看企业详情"
            );
        }
        
        return R.success(company);
    }

    /**
     * 创建企业
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or hasRole('COMPANY')")
    public R<Void> createCompany(@Valid @RequestBody Company company) {
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            log.info("Controller - 获取到的当前用户ID: {}", currentUserId);
            boolean success = companyService.createCompany(company, currentUserId);
            if (success) {
                return R.success(null);
            } else {
                return R.failed("创建失败");
            }
        } catch (Exception e) {
            log.error("创建企业失败", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * 前台用户创建企业（专用接口）
     * 中资企业用户在前台创建企业时使用此接口，自动设置所有权关系
     */
    @PostMapping("/frontend")
    @PreAuthorize("hasRole('COMPANY')")
    @Operation(summary = "前台创建企业", description = "中资企业用户在前台创建企业信息，自动关联当前用户ID")
    public R<Void> createCompanyForFrontend(@Valid @RequestBody Company company) {
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            log.info("前台创建企业 - 获取到的当前用户ID: {}", currentUserId);
            boolean success = companyService.createCompanyForFrontend(company, currentUserId);
            if (success) {
                return R.success(null);
            } else {
                return R.failed("创建失败");
            }
        } catch (Exception e) {
            log.error("前台创建企业失败", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * 更新企业信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @companyServiceImpl.hasPermission(#id, T(com.indochina.platform.security.SecurityUtils).getCurrentUserId())")
    public R<Void> updateCompany(@PathVariable Long id, @Valid @RequestBody Company company) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        company.setId(id);
        boolean success = companyService.updateCompany(company, currentUserId);
        
        if (success) {
            log.info("用户{}更新企业成功，企业ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}更新企业失败，企业ID：{}", currentUserId, id);
            return R.failed("更新企业失败");
        }
    }

    /**
     * 删除企业
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @companyServiceImpl.hasPermission(#id, T(com.indochina.platform.security.SecurityUtils).getCurrentUserId())")
    public R<Void> deleteCompany(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = companyService.deleteCompany(id, currentUserId);
        
        if (success) {
            log.info("用户{}删除企业成功，企业ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}删除企业失败，企业ID：{}", currentUserId, id);
            return R.failed("删除企业失败");
        }
    }

    /**
     * 批量删除企业
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchDeleteCompanies(@RequestBody List<Long> ids) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = companyService.batchDeleteCompanies(ids, currentUserId);
        
        if (success) {
            log.info("用户{}批量删除企业成功，数量：{}", currentUserId, ids.size());
            return R.success(null);
        } else {
            log.error("用户{}批量删除企业失败，ID列表：{}", currentUserId, ids);
            return R.failed("批量删除企业失败");
        }
    }

    /**
     * 转移企业所有权
     */
    @PutMapping("/{id}/transfer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @companyServiceImpl.hasPermission(#id, T(com.indochina.platform.security.SecurityUtils).getCurrentUserId())")
    public R<Void> transferOwnership(
            @PathVariable Long id,
            @RequestParam Long newOwnerId) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = companyService.transferOwnership(id, newOwnerId, currentUserId);
        
        if (success) {
            log.info("用户{}转移企业{}所有权给用户{}成功", currentUserId, id, newOwnerId);
            return R.success(null);
        } else {
            log.error("用户{}转移企业{}所有权给用户{}失败", currentUserId, id, newOwnerId);
            return R.failed("转移所有权失败");
        }
    }

    /**
     * 更新企业入盟状态
     */
    @PutMapping("/{id}/alliance-status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> updateAllianceStatus(
            @PathVariable Long id,
            @RequestParam String allianceStatus) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = companyService.updateAllianceStatus(id, allianceStatus, currentUserId);
        
        if (success) {
            log.info("用户{}更新企业{}入盟状态为{}成功", currentUserId, id, allianceStatus);
            return R.success(null);
        } else {
            log.error("用户{}更新企业{}入盟状态为{}失败", currentUserId, id, allianceStatus);
            return R.failed("更新入盟状态失败");
        }
    }

    /**
     * 批量更新企业入盟状态
     */
    @PutMapping("/batch/alliance-status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchUpdateAllianceStatus(
            @RequestBody List<Long> ids,
            @RequestParam String allianceStatus) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = companyService.batchUpdateAllianceStatus(ids, allianceStatus, currentUserId);
        
        if (success) {
            log.info("用户{}批量更新{}个企业入盟状态为{}成功", currentUserId, ids.size(), allianceStatus);
            return R.success(null);
        } else {
            log.error("用户{}批量更新企业入盟状态失败，ID列表：{}", currentUserId, ids);
            return R.failed("批量更新入盟状态失败");
        }
    }

    /**
     * 获取企业统计信息
     */
    @GetMapping("/statistics")
    public R<Object> getStatistics(
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Object statistics = companyService.getStatistics(currentUserId, ownerOnly);
        
        return R.success(statistics);
    }

    /**
     * 获取当前用户拥有的企业列表
     * 根据owner_user_id查询企业，返回完整的企业信息用于表单回填
     */
    @GetMapping("/owned-by-user")
    @PreAuthorize("hasRole('COMPANY') or hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    @Operation(summary = "获取用户拥有的企业列表", description = "根据owner_user_id查询当前用户拥有的企业列表，返回完整信息用于表单回填")
    public R<List<Company>> getCompaniesOwnedByUser(
            @RequestParam(required = false, defaultValue = "false") Boolean maskSensitive) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("获取用户拥有的企业列表 - 当前用户ID: {}, maskSensitive: {}", currentUserId, maskSensitive);
        
        List<Company> companies = companyService.getCompaniesByOwnerId(currentUserId, maskSensitive);
        log.info("查询结果 - 找到 {} 个企业", companies != null ? companies.size() : 0);
        
        return R.success(companies);
    }

    /**
     * 检查企业权限
     */
    @GetMapping("/{id}/permission")
    public R<Boolean> checkPermission(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean hasPermission = companyService.hasPermission(id, currentUserId);
        
        return R.success(hasPermission);
    }

    /**
     * 导出企业数据到Excel
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> exportCompanies(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String companyNature,
            @RequestParam(required = false) String industryType,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String allianceStatus,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly,
            @RequestParam(required = false, defaultValue = "true") Boolean maskSensitive,
            HttpServletRequest request) {
        
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            String username = SecurityUtils.getCurrentUsername();
            String userRole = SecurityUtils.getCurrentUserRole();
            
            Map<String, Object> queryParams = Map.of(
                "name", name != null ? name : "",
                "companyNature", companyNature != null ? companyNature : "",
                "industryType", industryType != null ? industryType : "",
                "city", city != null ? city : "",
                "allianceStatus", allianceStatus != null ? allianceStatus : "",
                "ownerOnly", ownerOnly,
                "currentUserId", currentUserId,
                "maskSensitive", maskSensitive
            );
            
            byte[] excelData = companyService.exportToExcel(queryParams);
            
            // 记录敏感信息访问日志（如果导出包含敏感信息）
            if (!maskSensitive) {
                String accessResult = dataDesensitizationUtils.canViewFullSensitiveData(currentUserId, userRole, null)
                        ? SensitiveDataAccessLog.AccessResult.SUCCESS.getCode()
                        : SensitiveDataAccessLog.AccessResult.DENIED.getCode();
                
                sensitiveDataAccessLogService.logSensitiveDataAccess(
                        currentUserId,
                        username,
                        userRole,
                        "COMPANY",
                        null, // 批量导出，没有特定的数据ID
                        null,
                        "contactName,contactPhone,contactEmail",
                        SensitiveDataAccessLog.AccessType.EXPORT.getCode(),
                        accessResult,
                        request,
                        "导出企业数据（包含敏感信息）"
                );
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "companies_" + 
                System.currentTimeMillis() + ".xlsx");
            
            log.info("用户{}导出企业数据成功，脱敏模式：{}", currentUserId, maskSensitive);
            return ResponseEntity.ok().headers(headers).body(excelData);
            
        } catch (Exception e) {
            log.error("导出企业数据失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 从Excel导入企业数据
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Map<String, Object>> importCompanies(@RequestParam("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            return R.failed("请选择要导入的文件");
        }
        
        if (!file.getOriginalFilename().toLowerCase().endsWith(".xlsx") && 
            !file.getOriginalFilename().toLowerCase().endsWith(".xls")) {
            return R.failed("请上传Excel格式文件(.xlsx或.xls)");
        }
        
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            
            Map<String, Object> result = companyService.importFromExcel(file, currentUserId);
            
            log.info("用户{}导入企业数据完成，结果：{}", currentUserId, result);
            return R.success(result);
            
        } catch (Exception e) {
            log.error("导入企业数据失败", e);
            return R.failed("导入失败：" + e.getMessage());
        }
    }

    /**
     * 下载企业导入模板
     */
    @GetMapping("/template")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> downloadTemplate() {
        
        try {
            byte[] templateData = companyService.generateImportTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "companies_template.xlsx");
            
            return ResponseEntity.ok().headers(headers).body(templateData);
            
        } catch (Exception e) {
            log.error("生成企业导入模板失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
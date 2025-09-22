package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.AllianceProject;
import com.indochina.platform.entity.SensitiveDataAccessLog;
import com.indochina.platform.security.SecurityUtils;
import com.indochina.platform.service.AllianceProjectService;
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
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 联盟项目管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/alliance-projects")
@RequiredArgsConstructor
public class AllianceProjectController {

    private final AllianceProjectService projectService;
    private final SensitiveDataAccessLogService sensitiveDataAccessLogService;
    private final DataDesensitizationUtils dataDesensitizationUtils;

    /**
     * 分页查询联盟项目列表
     */
    @GetMapping("/page")
    public R<IPage<AllianceProject>> getProjectPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long allianceId,
            @RequestParam(required = false) String projectName,
            @RequestParam(required = false) String projectCode,
            @RequestParam(required = false) String projectType,
            @RequestParam(required = false) String projectStatus,
            @RequestParam(required = false) String projectPriority,
            @RequestParam(required = false) String leadUnit,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly) {
        
        Page<AllianceProject> page = new Page<>(current, size);
        // 允许匿名访问，如果没有登录用户则传入null
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 忽略异常，允许匿名访问
            log.debug("匿名用户访问项目列表接口");
        }
        
        IPage<AllianceProject> result = projectService.getProjectPage(
            page, allianceId, projectName, projectCode, projectType, projectStatus, projectPriority,
            leadUnit, ownerOnly, currentUserId
        );
        
        return R.success(result);
    }

    /**
     * 根据ID获取联盟项目详情
     */
    @GetMapping("/{id}")
    public R<AllianceProject> getProjectById(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        // 允许匿名访问，如果没有登录用户则传入null
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 忽略异常，允许匿名访问
            log.debug("匿名用户访问项目详情接口");
        }
        
        AllianceProject project = projectService.getProjectById(id, currentUserId);
        
        if (project == null) {
            return R.error("联盟项目不存在");
        }
        
        return R.success(project);
    }

    /**
     * 创建联盟项目
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or hasRole('COMPANY') or hasRole('UNIVERSITY')")
    public R<Void> createProject(@Valid @RequestBody AllianceProject project) {
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            log.info("Controller - 获取到的当前用户ID: {}", currentUserId);
            boolean success = projectService.createProject(project, currentUserId);
            if (success) {
                return R.success(null);
            } else {
                return R.failed("创建失败");
            }
        } catch (Exception e) {
            log.error("创建联盟项目失败", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * 更新联盟项目信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @allianceProjectService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> updateProject(@PathVariable Long id, @Valid @RequestBody AllianceProject project) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        project.setId(id);
        boolean success = projectService.updateProject(project, currentUserId);
        
        if (success) {
            log.info("用户{}更新联盟项目成功，项目ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}更新联盟项目失败，项目ID：{}", currentUserId, id);
            return R.failed("更新联盟项目失败");
        }
    }

    /**
     * 删除联盟项目
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @allianceProjectService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> deleteProject(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = projectService.deleteProject(id, currentUserId);
        
        if (success) {
            log.info("用户{}删除联盟项目成功，项目ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}删除联盟项目失败，项目ID：{}", currentUserId, id);
            return R.failed("删除联盟项目失败");
        }
    }

    /**
     * 批量删除联盟项目
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchDeleteProjects(@RequestBody List<Long> ids) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = projectService.batchDeleteProjects(ids, currentUserId);
        
        if (success) {
            log.info("用户{}批量删除联盟项目成功，数量：{}", currentUserId, ids.size());
            return R.success(null);
        } else {
            log.error("用户{}批量删除联盟项目失败，ID列表：{}", currentUserId, ids);
            return R.failed("批量删除联盟项目失败");
        }
    }

    /**
     * 转移联盟项目所有权
     */
    @PutMapping("/{id}/transfer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @allianceProjectService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> transferOwnership(
            @PathVariable Long id,
            @RequestParam Long newOwnerId) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = projectService.transferOwnership(id, newOwnerId, currentUserId);
        
        if (success) {
            log.info("用户{}转移联盟项目{}所有权给用户{}成功", currentUserId, id, newOwnerId);
            return R.success(null);
        } else {
            log.error("用户{}转移联盟项目{}所有权给用户{}失败", currentUserId, id, newOwnerId);
            return R.failed("转移所有权失败");
        }
    }

    /**
     * 更新联盟项目状态
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> updateProjectStatus(
            @PathVariable Long id,
            @RequestParam String projectStatus) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = projectService.updateProjectStatus(id, projectStatus, currentUserId);
        
        if (success) {
            log.info("用户{}更新联盟项目{}状态为{}成功", currentUserId, id, projectStatus);
            return R.success(null);
        } else {
            log.error("用户{}更新联盟项目{}状态为{}失败", currentUserId, id, projectStatus);
            return R.failed("更新项目状态失败");
        }
    }

    /**
     * 批量更新联盟项目状态
     */
    @PutMapping("/batch/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchUpdateProjectStatus(
            @RequestBody List<Long> ids,
            @RequestParam String projectStatus) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = projectService.batchUpdateProjectStatus(ids, projectStatus, currentUserId);
        
        if (success) {
            log.info("用户{}批量更新{}个联盟项目状态为{}成功", currentUserId, ids.size(), projectStatus);
            return R.success(null);
        } else {
            log.error("用户{}批量更新联盟项目状态失败，ID列表：{}", currentUserId, ids);
            return R.failed("批量更新项目状态失败");
        }
    }

    /**
     * 更新联盟项目进度
     */
    @PutMapping("/{id}/progress")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @allianceProjectService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> updateProjectProgress(
            @PathVariable Long id,
            @RequestParam Integer projectProgress) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = projectService.updateProjectProgress(id, projectProgress, currentUserId);
        
        if (success) {
            log.info("用户{}更新联盟项目{}进度为{}%成功", currentUserId, id, projectProgress);
            return R.success(null);
        } else {
            log.error("用户{}更新联盟项目{}进度为{}%失败", currentUserId, id, projectProgress);
            return R.failed("更新项目进度失败");
        }
    }

    /**
     * 更新联盟项目预算
     */
    @PutMapping("/{id}/budget")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @allianceProjectService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> updateProjectBudget(
            @PathVariable Long id,
            @RequestParam BigDecimal projectBudget) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = projectService.updateProjectBudget(id, projectBudget, currentUserId);
        
        if (success) {
            log.info("用户{}更新联盟项目{}预算为{}成功", currentUserId, id, projectBudget);
            return R.success(null);
        } else {
            log.error("用户{}更新联盟项目{}预算为{}失败", currentUserId, id, projectBudget);
            return R.failed("更新项目预算失败");
        }
    }

    /**
     * 更新联盟项目实际花费
     */
    @PutMapping("/{id}/actual-cost")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @allianceProjectService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> updateActualCost(
            @PathVariable Long id,
            @RequestParam BigDecimal actualCost) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = projectService.updateProjectActualCost(id, actualCost, currentUserId);
        
        if (success) {
            log.info("用户{}更新联盟项目{}实际花费为{}成功", currentUserId, id, actualCost);
            return R.success(null);
        } else {
            log.error("用户{}更新联盟项目{}实际花费为{}失败", currentUserId, id, actualCost);
            return R.failed("更新项目实际花费失败");
        }
    }

    /**
     * 根据联盟ID获取项目列表
     */
    @GetMapping("/alliance/{allianceId}")
    public R<List<AllianceProject>> getProjectsByAllianceId(
            @PathVariable Long allianceId) {
        
        // 允许匿名访问，如果没有登录用户则传入null
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 忽略异常，允许匿名访问
            log.debug("匿名用户访问联盟项目列表接口");
        }
        
        List<AllianceProject> projects = projectService.getProjectsByAllianceId(allianceId, currentUserId);
        
        return R.success(projects);
    }

    /**
     * 根据项目状态获取项目列表
     */
    @GetMapping("/status/{projectStatus}")
    public R<List<AllianceProject>> getProjectsByStatus(
            @PathVariable String projectStatus) {
        
        // 允许匿名访问，如果没有登录用户则传入null
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 忽略异常，允许匿名访问
            log.debug("匿名用户访问项目状态列表接口");
        }
        
        List<AllianceProject> projects = projectService.getProjectsByStatus(projectStatus, currentUserId);
        
        return R.success(projects);
    }

    /**
     * 获取即将到期的项目列表
     */
    @GetMapping("/expiring")
    public R<List<AllianceProject>> getExpiringProjects(
            @RequestParam(defaultValue = "30") Integer days) {
        
        // 允许匿名访问，如果没有登录用户则传入null
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 忽略异常，允许匿名访问
            log.debug("匿名用户访问即将到期项目接口");
        }
        
        List<AllianceProject> projects = projectService.getProjectsDueSoon(days, currentUserId);
        
        return R.success(projects);
    }

    /**
     * 获取联盟项目统计信息
     */
    @GetMapping("/statistics")
    public R<Object> getStatistics(
            @RequestParam(required = false) Long allianceId,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly) {
        
        // 允许匿名访问，如果没有登录用户则传入null
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 忽略异常，允许匿名访问
            log.debug("匿名用户访问项目统计信息接口");
        }
        
        Object statistics = projectService.getStatistics(allianceId, currentUserId, ownerOnly);
        
        return R.success(statistics);
    }

    /**
     * 检查联盟项目权限
     */
    @GetMapping("/{id}/permission")
    public R<Boolean> checkPermission(@PathVariable Long id) {
        // 允许匿名访问，如果没有登录用户则传入null
        Long currentUserId = null;
        try {
            currentUserId = SecurityUtils.getCurrentUserId();
        } catch (Exception e) {
            // 忽略异常，允许匿名访问
            log.debug("匿名用户检查项目权限");
        }
        
        boolean hasPermission = projectService.hasPermission(id, currentUserId);
        
        return R.success(hasPermission);
    }

    /**
     * 导出联盟项目数据到Excel
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> exportProjects(
            @RequestParam(required = false) Long allianceId,
            @RequestParam(required = false) String projectName,
            @RequestParam(required = false) String projectType,
            @RequestParam(required = false) String projectStatus,
            @RequestParam(required = false) String projectPriority,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly,
            HttpServletRequest request) {
        
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            String username = SecurityUtils.getCurrentUsername();
            String userRole = SecurityUtils.getCurrentUserRole();
            
            Map<String, Object> queryParams = Map.of(
                "allianceId", allianceId != null ? allianceId : "",
                "projectName", projectName != null ? projectName : "",
                "projectType", projectType != null ? projectType : "",
                "projectStatus", projectStatus != null ? projectStatus : "",
                "projectPriority", projectPriority != null ? projectPriority : "",
                "ownerOnly", ownerOnly,
                "currentUserId", currentUserId
            );
            
            byte[] excelData = projectService.exportToExcel(queryParams);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "alliance_projects_" + 
                System.currentTimeMillis() + ".xlsx");
            
            log.info("用户{}导出联盟项目数据成功", currentUserId);
            return ResponseEntity.ok().headers(headers).body(excelData);
            
        } catch (Exception e) {
            log.error("导出联盟项目数据失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 从Excel导入联盟项目数据
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Map<String, Object>> importProjects(@RequestParam("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            return R.failed("请选择要导入的文件");
        }
        
        if (!file.getOriginalFilename().toLowerCase().endsWith(".xlsx") && 
            !file.getOriginalFilename().toLowerCase().endsWith(".xls")) {
            return R.failed("请上传Excel格式文件(.xlsx或.xls)");
        }
        
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            
            Map<String, Object> result = projectService.importFromExcel(file, currentUserId);
            
            log.info("用户{}导入联盟项目数据完成，结果：{}", currentUserId, result);
            return R.success(result);
            
        } catch (Exception e) {
            log.error("导入联盟项目数据失败", e);
            return R.failed("导入失败：" + e.getMessage());
        }
    }

    /**
     * 下载联盟项目导入模板
     */
    @GetMapping("/template")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> downloadTemplate() {
        
        try {
            byte[] templateData = projectService.generateImportTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "alliance_projects_template.xlsx");
            
            return ResponseEntity.ok().headers(headers).body(templateData);
            
        } catch (Exception e) {
            log.error("生成联盟项目导入模板失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
package com.indochina.platform.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.common.R;
import com.indochina.platform.entity.AllianceMember;
import com.indochina.platform.entity.SensitiveDataAccessLog;
import com.indochina.platform.security.SecurityUtils;
import com.indochina.platform.service.AllianceMemberService;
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
 * 联盟成员管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/alliance-members")
@RequiredArgsConstructor
public class AllianceMemberController {

    private final AllianceMemberService memberService;
    private final SensitiveDataAccessLogService sensitiveDataAccessLogService;
    private final DataDesensitizationUtils dataDesensitizationUtils;

    /**
     * 分页查询联盟成员列表
     */
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or hasRole('COMPANY') or hasRole('UNIVERSITY')")
    public R<IPage<AllianceMember>> getMemberPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Long allianceId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        
        Page<AllianceMember> page = new Page<>(current, size);
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        IPage<AllianceMember> result = memberService.getMemberPage(
            page, allianceId, name, type, status, currentUserId
        );
        
        return R.success(result);
    }

    /**
     * 根据ID获取联盟成员详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or hasRole('COMPANY') or hasRole('UNIVERSITY')")
    public R<AllianceMember> getMemberById(@PathVariable Long id) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        AllianceMember member = memberService.getMemberById(id, currentUserId);
        
        return R.success(member);
    }

    /**
     * 创建联盟成员
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or hasRole('COMPANY') or hasRole('UNIVERSITY')")
    public R<Void> createMember(@Valid @RequestBody AllianceMember member) {
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            log.info("Controller - 获取到的当前用户ID: {}", currentUserId);
            boolean success = memberService.createMember(member, currentUserId);
            if (success) {
                return R.success(null);
            } else {
                return R.failed("创建失败");
            }
        } catch (Exception e) {
            log.error("创建联盟成员失败", e);
            return R.failed(e.getMessage());
        }
    }

    /**
     * 更新联盟成员信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @allianceMemberService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> updateMember(@PathVariable Long id, @Valid @RequestBody AllianceMember member) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        member.setId(id);
        boolean success = memberService.updateMember(member, currentUserId);
        
        if (success) {
            log.info("用户{}更新联盟成员成功，成员ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}更新联盟成员失败，成员ID：{}", currentUserId, id);
            return R.failed("更新联盟成员失败");
        }
    }

    /**
     * 删除联盟成员
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @allianceMemberService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> deleteMember(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = memberService.deleteMember(id, currentUserId);
        
        if (success) {
            log.info("用户{}删除联盟成员成功，成员ID：{}", currentUserId, id);
            return R.success(null);
        } else {
            log.error("用户{}删除联盟成员失败，成员ID：{}", currentUserId, id);
            return R.failed("删除联盟成员失败");
        }
    }

    /**
     * 批量删除联盟成员
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchDeleteMembers(@RequestBody List<Long> ids) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = memberService.batchDeleteMembers(ids, currentUserId);
        
        if (success) {
            log.info("用户{}批量删除联盟成员成功，数量：{}", currentUserId, ids.size());
            return R.success(null);
        } else {
            log.error("用户{}批量删除联盟成员失败，ID列表：{}", currentUserId, ids);
            return R.failed("批量删除联盟成员失败");
        }
    }

    /**
     * 转移联盟成员所有权
     */
    @PutMapping("/{id}/transfer")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN') or @allianceMemberService.hasPermission(#id, @SecurityUtils.getCurrentUserId())")
    public R<Void> transferOwnership(
            @PathVariable Long id,
            @RequestParam Long newOwnerId) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = memberService.transferOwnership(id, newOwnerId, currentUserId);
        
        if (success) {
            log.info("用户{}转移联盟成员{}所有权给用户{}成功", currentUserId, id, newOwnerId);
            return R.success(null);
        } else {
            log.error("用户{}转移联盟成员{}所有权给用户{}失败", currentUserId, id, newOwnerId);
            return R.failed("转移所有权失败");
        }
    }

    /**
     * 更新联盟成员状态
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> updateMemberStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = memberService.updateMemberStatus(id, status, currentUserId);
        
        if (success) {
            log.info("用户{}更新联盟成员{}状态为{}成功", currentUserId, id, status);
            return R.success(null);
        } else {
            log.error("用户{}更新联盟成员{}状态为{}失败", currentUserId, id, status);
            return R.failed("更新成员状态失败");
        }
    }

    /**
     * 批量更新联盟成员状态
     */
    @PutMapping("/batch/status")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> batchUpdateMemberStatus(
            @RequestBody List<Long> ids,
            @RequestParam String status) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = memberService.batchUpdateMemberStatus(ids, status, currentUserId);
        
        if (success) {
            log.info("用户{}批量更新{}个联盟成员状态为{}成功", currentUserId, ids.size(), status);
            return R.success(null);
        } else {
            log.error("用户{}批量更新联盟成员状态失败，ID列表：{}", currentUserId, ids);
            return R.failed("批量更新成员状态失败");
        }
    }

    /**
     * 更新联盟成员角色
     */
    @PutMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Void> updateMemberRole(
            @PathVariable Long id,
            @RequestParam String memberRole) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        
        boolean success = memberService.updateMemberRole(id, memberRole, currentUserId);
        
        if (success) {
            log.info("用户{}更新联盟成员{}角色为{}成功", currentUserId, id, memberRole);
            return R.success(null);
        } else {
            log.error("用户{}更新联盟成员{}角色为{}失败", currentUserId, id, memberRole);
            return R.failed("更新成员角色失败");
        }
    }

    /**
     * 根据联盟ID获取成员列表
     */
    @GetMapping("/alliance/{allianceId}")
    public R<List<AllianceMember>> getMembersByAllianceId(@PathVariable Long allianceId) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        List<AllianceMember> members = memberService.getMembersByAllianceId(allianceId, currentUserId);
        
        return R.success(members);
    }

    /**
     * 获取联盟成员统计信息
     */
    @GetMapping("/statistics")
    public R<Object> getStatistics(
            @RequestParam(required = false) Long allianceId,
            @RequestParam(required = false, defaultValue = "false") Boolean ownerOnly) {
        
        Long currentUserId = SecurityUtils.getCurrentUserId();
        Object statistics = memberService.getStatistics(allianceId, currentUserId, ownerOnly);
        
        return R.success(statistics);
    }

    /**
     * 获取联盟成员公开统计信息（无需认证）
     * 用于前台产教联盟页面显示成员统计数据
     */
    @GetMapping("/public/statistics")
    public R<Object> getPublicStatistics(
            @RequestParam(required = false, defaultValue = "1") Long allianceId) {
        
        // 公开接口，不需要用户认证，传入null作为currentUserId
        Object statistics = memberService.getStatistics(allianceId, null, false);
        
        return R.success(statistics);
    }

    /**
     * 检查联盟成员权限
     */
    @GetMapping("/{id}/permission")
    public R<Boolean> checkPermission(@PathVariable Long id) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        boolean hasPermission = memberService.hasPermission(id, currentUserId);
        
        return R.success(hasPermission);
    }

    /**
     * 导出联盟成员数据到Excel
     */
    @GetMapping("/export")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> exportMembers(
            @RequestParam(required = false) Long allianceId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            String username = SecurityUtils.getCurrentUsername();
            String userRole = SecurityUtils.getCurrentUserRole();
            
            Map<String, Object> queryParams = Map.of(
                "allianceId", allianceId != null ? allianceId : "",
                "name", name != null ? name : "",
                "type", type != null ? type : "",
                "status", status != null ? status : "",
                "currentUserId", currentUserId
            );
            
            byte[] excelData = memberService.exportToExcel(queryParams);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "alliance_members_" + 
                System.currentTimeMillis() + ".xlsx");
            
            log.info("用户{}导出联盟成员数据成功", currentUserId);
            return ResponseEntity.ok().headers(headers).body(excelData);
            
        } catch (Exception e) {
            log.error("导出联盟成员数据失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 从Excel导入联盟成员数据
     */
    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Map<String, Object>> importMembers(@RequestParam("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            return R.failed("请选择要导入的文件");
        }
        
        if (!file.getOriginalFilename().toLowerCase().endsWith(".xlsx") && 
            !file.getOriginalFilename().toLowerCase().endsWith(".xls")) {
            return R.failed("请上传Excel格式文件(.xlsx或.xls)");
        }
        
        try {
            Long currentUserId = SecurityUtils.getCurrentUserId();
            
            Map<String, Object> result = memberService.importFromExcel(file, currentUserId);
            
            log.info("用户{}导入联盟成员数据完成，结果：{}", currentUserId, result);
            return R.success(result);
            
        } catch (Exception e) {
            log.error("导入联盟成员数据失败", e);
            return R.failed("导入失败：" + e.getMessage());
        }
    }

    /**
     * 下载联盟成员导入模板
     */
    @GetMapping("/template")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public ResponseEntity<byte[]> downloadTemplate() {
        
        try {
            byte[] templateData = memberService.generateImportTemplate();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "alliance_members_template.xlsx");
            
            return ResponseEntity.ok().headers(headers).body(templateData);
            
        } catch (Exception e) {
            log.error("生成联盟成员导入模板失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
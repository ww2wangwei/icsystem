package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.AllianceProject;
import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.mapper.AllianceProjectMapper;
import com.indochina.platform.service.AllianceProjectService;
import com.indochina.platform.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

/**
 * 联盟项目业务逻辑实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AllianceProjectServiceImpl extends BaseServiceImpl<AllianceProjectMapper, AllianceProject> implements AllianceProjectService {

    private final UserService userService;

    @Override
    public IPage<AllianceProject> getProjectPage(Page<AllianceProject> page, Long allianceId, String projectName, 
                                                String projectCode, String projectType, String projectStatus, 
                                                String projectPriority, String leadUnit, Boolean ownerOnly, 
                                                Long currentUserId) {
        
        LambdaQueryWrapper<AllianceProject> wrapper = new LambdaQueryWrapper<>();
        
        // 基本条件查询
        wrapper.eq(allianceId != null, AllianceProject::getAllianceId, allianceId)
               .like(StringUtils.hasText(projectName), AllianceProject::getProjectName, projectName)
               .eq(StringUtils.hasText(projectCode), AllianceProject::getProjectCode, projectCode)
               .eq(StringUtils.hasText(projectType), AllianceProject::getProjectType, projectType)
               .eq(StringUtils.hasText(projectStatus), AllianceProject::getProjectStatus, projectStatus)
               .eq(StringUtils.hasText(projectPriority), AllianceProject::getPriority, projectPriority)
                .like(StringUtils.hasText(leadUnit), AllianceProject::getLeadOrganization, leadUnit);
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            wrapper.and(w -> w.eq(AllianceProject::getOwnerUserId, currentUserId)
                             .or()
                             .eq(AllianceProject::getCreateBy, currentUserId));
        }
        
        // 排序
        wrapper.orderByDesc(AllianceProject::getStartDate)
               .orderByDesc(AllianceProject::getCreateTime);
        
        IPage<AllianceProject> result = this.page(page, wrapper);
        
        return result;
    }

    @Override
    public AllianceProject getProjectById(Long id, Long currentUserId) {
        AllianceProject project = this.getById(id);
        if (project == null) {
            return null;
        }
        
        return project;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createProject(AllianceProject project, Long currentUserId) {
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        // 设置创建信息
        project.setCreateBy(currentUserId);
        project.setCreateTime(LocalDateTime.now());
        
        // 根据用户类型设置所属用户
        if (UserType.CHINA_COMPANY.equals(currentUser.getUserType()) || 
            UserType.INDONESIA_UNIVERSITY.equals(currentUser.getUserType()) ||
            UserType.ADMIN.equals(currentUser.getUserType()) || 
            UserType.SUPER_ADMIN.equals(currentUser.getUserType())) {
            
            // 设置数据归属
            if (project.getOwnerUserId() == null) {
                if (!UserType.ADMIN.equals(currentUser.getUserType()) && 
                    !UserType.SUPER_ADMIN.equals(currentUser.getUserType())) {
                    project.setOwnerUserId(currentUserId);
                }
            }
        } else {
            throw new AccessDeniedException("您没有权限创建联盟项目信息");
        }
        
        // 默认设置
        if (project.getProjectStatus() == null) {
            project.setProjectStatus("planning");
        }
        
        if (project.getPriority() == null) {
            project.setPriority("medium");
        }
        
        if (project.getProgress() == null) {
            project.setProgress(0);
        }
        
        if (project.getActualCost() == null) {
            project.setActualCost(BigDecimal.ZERO);
        }
        
        return this.save(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProject(AllianceProject project, Long currentUserId) {
        // 检查数据权限
        if (!hasPermission(project.getId(), currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此联盟项目信息");
        }
        
        // 设置更新信息
        project.setUpdateBy(currentUserId);
        project.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProject(Long id, Long currentUserId) {
        // 检查数据权限
        if (!hasPermission(id, currentUserId)) {
            throw new AccessDeniedException("您没有权限删除此联盟项目信息");
        }
        
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteProjects(List<Long> ids, Long currentUserId) {
        // 检查所有数据的权限
        for (Long id : ids) {
            if (!hasPermission(id, currentUserId)) {
                throw new AccessDeniedException("您没有权限删除部分联盟项目信息");
            }
        }
        
        return this.removeByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean transferOwnership(Long projectId, Long newOwnerId, Long currentUserId) {
        // 检查权限
        if (!hasPermission(projectId, currentUserId)) {
            throw new AccessDeniedException("您没有权限转移此联盟项目的所有权");
        }
        
        // 检查新拥有者是否存在
        User newOwner = userService.getById(newOwnerId);
        if (newOwner == null) {
            throw new IllegalArgumentException("新拥有者不存在");
        }
        
        LambdaUpdateWrapper<AllianceProject> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AllianceProject::getId, projectId)
               .set(AllianceProject::getOwnerUserId, newOwnerId)
               .set(AllianceProject::getUpdateBy, currentUserId)
               .set(AllianceProject::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProjectStatus(Long projectId, String projectStatus, Long currentUserId) {
        // 检查权限
        if (!hasPermission(projectId, currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此联盟项目的状态");
        }
        
        LambdaUpdateWrapper<AllianceProject> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AllianceProject::getId, projectId)
               .set(AllianceProject::getProjectStatus, projectStatus)
               .set(AllianceProject::getUpdateBy, currentUserId)
               .set(AllianceProject::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateProjectStatus(List<Long> ids, String projectStatus, Long currentUserId) {
        // 检查所有数据的权限
        for (Long id : ids) {
            if (!hasPermission(id, currentUserId)) {
                throw new AccessDeniedException("您没有权限修改部分联盟项目的状态");
            }
        }
        
        LambdaUpdateWrapper<AllianceProject> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(AllianceProject::getId, ids)
               .set(AllianceProject::getProjectStatus, projectStatus)
               .set(AllianceProject::getUpdateBy, currentUserId)
               .set(AllianceProject::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProjectProgress(Long projectId, Integer progress, Long currentUserId) {
        // 检查权限
        if (!hasPermission(projectId, currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此联盟项目的进度");
        }
        
        // 验证进度范围
        if (progress < 0 || progress > 100) {
            throw new IllegalArgumentException("项目进度必须在0-100之间");
        }
        
        LambdaUpdateWrapper<AllianceProject> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AllianceProject::getId, projectId)
               .set(AllianceProject::getProgress, progress)
               .set(AllianceProject::getUpdateBy, currentUserId)
               .set(AllianceProject::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProjectBudget(Long projectId, BigDecimal budget, Long currentUserId) {
        // 检查权限
        if (!hasPermission(projectId, currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此联盟项目的预算");
        }
        
        LambdaUpdateWrapper<AllianceProject> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AllianceProject::getId, projectId)
               .set(AllianceProject::getBudget, budget)
               .set(AllianceProject::getUpdateBy, currentUserId)
               .set(AllianceProject::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProjectActualCost(Long projectId, BigDecimal actualCost, Long currentUserId) {
        // 检查权限
        if (!hasPermission(projectId, currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此联盟项目的实际花费");
        }
        
        LambdaUpdateWrapper<AllianceProject> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AllianceProject::getId, projectId)
               .set(AllianceProject::getActualCost, actualCost)
               .set(AllianceProject::getUpdateBy, currentUserId)
               .set(AllianceProject::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    public List<AllianceProject> getProjectsByAllianceId(Long allianceId, Long currentUserId) {
        LambdaQueryWrapper<AllianceProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AllianceProject::getAllianceId, allianceId)
               .orderByDesc(AllianceProject::getStartDate);
        
        List<AllianceProject> projects = this.list(wrapper);
        
        return projects;
    }

    @Override
    public List<AllianceProject> getProjectsByStatus(String projectStatus, Long currentUserId) {
        LambdaQueryWrapper<AllianceProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AllianceProject::getProjectStatus, projectStatus)
               .orderByDesc(AllianceProject::getStartDate);
        
        List<AllianceProject> projects = this.list(wrapper);
        
        return projects;
    }

    @Override
    public List<AllianceProject> getProjectsDueSoon(Integer days, Long currentUserId) {
        LocalDateTime targetDate = LocalDateTime.now().plusDays(days);
        
        LambdaQueryWrapper<AllianceProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.le(AllianceProject::getEndDate, targetDate)
                .ge(AllianceProject::getEndDate, LocalDateTime.now())
               .ne(AllianceProject::getProjectStatus, "completed")
               .ne(AllianceProject::getProjectStatus, "cancelled")
               .orderByAsc(AllianceProject::getEndDate);
        
        List<AllianceProject> projects = this.list(wrapper);
        
        return projects;
    }

    @Override
    public Object getStatistics(Long allianceId, Long currentUserId, Boolean ownerOnly) {
        LambdaQueryWrapper<AllianceProject> wrapper = new LambdaQueryWrapper<>();
        
        // 联盟ID过滤
        if (allianceId != null) {
            wrapper.eq(AllianceProject::getAllianceId, allianceId);
        }
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            wrapper.and(w -> w.eq(AllianceProject::getOwnerUserId, currentUserId)
                             .or()
                             .eq(AllianceProject::getCreateBy, currentUserId));
        }
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 总数统计
        Long totalCount = this.count(wrapper);
        statistics.put("totalCount", totalCount);
        
        // 按项目类型统计
        Map<String, Long> typeStats = new HashMap<>();
        for (AllianceProject.ProjectType type : AllianceProject.ProjectType.values()) {
            LambdaQueryWrapper<AllianceProject> typeWrapper = wrapper.clone();
            typeWrapper.eq(AllianceProject::getProjectType, type.getCode());
            Long count = this.count(typeWrapper);
            typeStats.put(type.getDescription(), count);
        }
        statistics.put("typeStats", typeStats);
        
        // 按项目状态统计
        Map<String, Long> statusStats = new HashMap<>();
        for (AllianceProject.ProjectStatus status : AllianceProject.ProjectStatus.values()) {
            LambdaQueryWrapper<AllianceProject> statusWrapper = wrapper.clone();
            statusWrapper.eq(AllianceProject::getProjectStatus, status.getCode());
            Long count = this.count(statusWrapper);
            statusStats.put(status.getDescription(), count);
        }
        statistics.put("statusStats", statusStats);
        
        // 按项目优先级统计
        Map<String, Long> priorityStats = new HashMap<>();
        for (AllianceProject.Priority priority : AllianceProject.Priority.values()) {
            LambdaQueryWrapper<AllianceProject> priorityWrapper = wrapper.clone();
            priorityWrapper.eq(AllianceProject::getPriority, priority.getCode());
            Long count = this.count(priorityWrapper);
            priorityStats.put(priority.getDescription(), count);
        }
        statistics.put("priorityStats", priorityStats);
        
        // 预算统计
        List<AllianceProject> projects = this.list(wrapper);
        BigDecimal totalBudget = projects.stream()
                .filter(p -> p.getBudget() != null)
                .map(AllianceProject::getBudget)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalActualCost = projects.stream()
                .filter(p -> p.getActualCost() != null)
                .map(AllianceProject::getActualCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        statistics.put("totalBudget", totalBudget);
        statistics.put("totalActualCost", totalActualCost);
        
        // 平均进度
        Double avgProgress = projects.stream()
                .filter(p -> p.getProgress() != null)
                .mapToInt(AllianceProject::getProgress)
                .average()
                .orElse(0.0);
        statistics.put("avgProgress", avgProgress);
        
        return statistics;
    }

    @Override
    public boolean hasPermission(Long projectId, Long currentUserId) {
        if (currentUserId == null) {
            return false;
        }
        
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            return false;
        }
        
        // 超级管理员和管理员有所有权限
        if (UserType.SUPER_ADMIN.equals(currentUser.getUserType()) || 
            UserType.ADMIN.equals(currentUser.getUserType())) {
            return true;
        }
        
        // 获取项目信息
        AllianceProject project = this.getById(projectId);
        if (project == null) {
            return false;
        }
        
        // 检查是否为数据拥有者或创建者
        return Objects.equals(project.getOwnerUserId(), currentUserId) || 
               Objects.equals(project.getCreateBy(), currentUserId);
    }



    @Override
    public byte[] exportToExcel(Map<String, Object> queryParams) {
        try {
            // 获取所有项目数据
            List<AllianceProject> projects = this.list();
            
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("联盟项目信息");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID", "联盟ID", "项目名称", "项目编号", "项目类型", "项目状态", "项目优先级", 
                "项目描述", "项目目标", "牵头单位", "参与单位", "项目预算", "实际花费", 
                "开始时间", "结束时间", "项目进度", "项目成果", "联系人", "联系电话", "联系邮箱", "创建时间"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 填充数据行
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < projects.size(); i++) {
                AllianceProject project = projects.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(project.getId() != null ? project.getId() : 0);
                row.createCell(1).setCellValue(project.getAllianceId() != null ? project.getAllianceId() : 0);
                row.createCell(2).setCellValue(project.getProjectName() != null ? project.getProjectName() : "");
                row.createCell(3).setCellValue(project.getProjectCode() != null ? project.getProjectCode() : "");
                row.createCell(4).setCellValue(project.getProjectType() != null ? project.getProjectType() : "");
                row.createCell(5).setCellValue(project.getProjectStatus() != null ? project.getProjectStatus() : "");
                row.createCell(6).setCellValue(project.getPriority() != null ? project.getPriority() : "");
                row.createCell(7).setCellValue(project.getDescription() != null ? project.getDescription() : "");
                row.createCell(8).setCellValue(project.getObjectives() != null ? project.getObjectives() : "");
                row.createCell(9).setCellValue(project.getLeadOrganization() != null ? project.getLeadOrganization() : "");
                row.createCell(10).setCellValue(project.getParticipatingOrganizations() != null ? project.getParticipatingOrganizations() : "");
                row.createCell(11).setCellValue(project.getBudget() != null ? project.getBudget().toString() : "");
                row.createCell(12).setCellValue(project.getActualCost() != null ? project.getActualCost().toString() : "");
                row.createCell(13).setCellValue(project.getStartDate() != null ? project.getStartDate().toString() : "");
                row.createCell(14).setCellValue(project.getEndDate() != null ? project.getEndDate().toString() : "");
                row.createCell(15).setCellValue(project.getProgress() != null ? project.getProgress() : 0);
                row.createCell(16).setCellValue(project.getAchievements() != null ? project.getAchievements() : "");
                row.createCell(17).setCellValue(project.getContactName() != null ? project.getContactName() : "");
                row.createCell(18).setCellValue(project.getContactPhone() != null ? project.getContactPhone() : "");
                row.createCell(19).setCellValue(project.getContactEmail() != null ? project.getContactEmail() : "");
                row.createCell(20).setCellValue(project.getCreateTime() != null ? project.getCreateTime().format(formatter) : "");
            }
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("导出Excel失败", e);
            throw new RuntimeException("导出Excel失败", e);
        }
    }

    @Override
    public Map<String, Object> importFromExcel(MultipartFile file, Long currentUserId) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        
        try {
            Workbook workbook = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            
            // 跳过标题行，从第二行开始处理
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    AllianceProject project = new AllianceProject();
                    project.setAllianceId(Long.valueOf(getCellValue(row.getCell(1))));
                    project.setProjectName(getCellValue(row.getCell(2)));
                    project.setProjectCode(getCellValue(row.getCell(3)));
                    project.setProjectType(getCellValue(row.getCell(4)));
                    project.setProjectStatus(getCellValue(row.getCell(5)));
                    project.setPriority(getCellValue(row.getCell(6)));
                    project.setDescription(getCellValue(row.getCell(7)));
                    project.setObjectives(getCellValue(row.getCell(8)));
                    project.setLeadOrganization(getCellValue(row.getCell(9)));
                    project.setParticipatingOrganizations(getCellValue(row.getCell(10)));
                    
                    String budgetStr = getCellValue(row.getCell(11));
                    if (StringUtils.hasText(budgetStr)) {
                        project.setBudget(new BigDecimal(budgetStr));
                    }
                    
                    project.setContactName(getCellValue(row.getCell(17)));
                    project.setContactPhone(getCellValue(row.getCell(18)));
                    project.setContactEmail(getCellValue(row.getCell(19)));
                    
                    if (createProject(project, currentUserId)) {
                        successCount++;
                    }
                } catch (Exception e) {
                    errors.add("第" + (i + 1) + "行导入失败: " + e.getMessage());
                }
            }
            
            workbook.close();
        } catch (IOException e) {
            log.error("读取Excel文件失败", e);
            errors.add("读取Excel文件失败: " + e.getMessage());
        }
        
        result.put("successCount", successCount);
        result.put("errorCount", errors.size());
        result.put("errors", errors);
        
        return result;
    }

    @Override
    public byte[] generateImportTemplate() {
        try {
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("联盟项目导入模板");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID(导入时忽略)", "联盟ID*", "项目名称*", "项目编号", "项目类型*", "项目状态(默认planning)", "项目优先级(默认medium)", 
                "项目描述", "项目目标", "牵头单位*", "参与单位", "项目预算", "实际花费(自动生成)", 
                "开始时间(格式:yyyy-MM-dd HH:mm:ss)", "结束时间(格式:yyyy-MM-dd HH:mm:ss)", "项目进度(默认0)", "项目成果", 
                "联系人*", "联系电话*", "联系邮箱*", "创建时间(自动生成)"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            return outputStream.toByteArray();
        } catch (IOException e) {
            log.error("生成导入模板失败", e);
            throw new RuntimeException("生成导入模板失败", e);
        }
    }

    /**
     * 获取单元格值
     */
    private String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                return String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            default:
                return "";
        }
    }
    
    @Override
    public List<Map<String, Object>> getProjectTrend(String period, Integer limit) {
        try {
            List<Map<String, Object>> result = new ArrayList<>();
            
            // 根据时间周期构建SQL查询
            String dateFormat;
            String dateGroupBy;
            
            switch (period.toLowerCase()) {
                case "year":
                    dateFormat = "%Y";
                    dateGroupBy = "YEAR(start_date)";
                    break;
                case "quarter":
                    dateFormat = "%Y-Q%q";
                    dateGroupBy = "YEAR(start_date), QUARTER(start_date)";
                    break;
                case "month":
                default:
                    dateFormat = "%Y-%m";
                    dateGroupBy = "YEAR(start_date), MONTH(start_date)";
                    break;
            }
            
            // 构建查询SQL
            String sql = String.format(
                "SELECT " +
                "  DATE_FORMAT(start_date, '%s') as period, " +
                "  COUNT(*) as new_projects, " +
                "  SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed_projects, " +
                "  SUM(CASE WHEN status IN ('planning', 'in_progress') THEN 1 ELSE 0 END) as active_projects, " +
                "  COUNT(*) as total_projects " +
                "FROM alliance_project " +
                "WHERE start_date IS NOT NULL " +
                "GROUP BY %s " +
                "ORDER BY %s DESC " +
                "LIMIT ?",
                dateFormat, dateGroupBy, dateGroupBy
            );
            
            // 执行查询
            List<Map<String, Object>> queryResult = baseMapper.selectMaps(
                new QueryWrapper<AllianceProject>()
                    .last(sql.replace("?", String.valueOf(limit)))
            );
            
            // 如果没有数据，生成默认的空数据
            if (queryResult.isEmpty()) {
                LocalDate now = LocalDate.now();
                for (int i = limit - 1; i >= 0; i--) {
                    Map<String, Object> emptyData = new HashMap<>();
                    LocalDate date;
                    
                    switch (period.toLowerCase()) {
                        case "year":
                            date = now.minusYears(i);
                            emptyData.put("period", date.format(DateTimeFormatter.ofPattern("yyyy")));
                            break;
                        case "quarter":
                            date = now.minusMonths(i * 3);
                            int quarter = (date.getMonthValue() - 1) / 3 + 1;
                            emptyData.put("period", date.getYear() + "-Q" + quarter);
                            break;
                        case "month":
                        default:
                            date = now.minusMonths(i);
                            emptyData.put("period", date.format(DateTimeFormatter.ofPattern("yyyy-MM")));
                            break;
                    }
                    
                    emptyData.put("new_projects", 0);
                    emptyData.put("completed_projects", 0);
                    emptyData.put("active_projects", 0);
                    emptyData.put("total_projects", 0);
                    result.add(emptyData);
                }
            } else {
                result.addAll(queryResult);
            }
            
            // 按时间顺序排序（最新的在前）
            result.sort((a, b) -> {
                String periodA = (String) a.get("period");
                String periodB = (String) b.get("period");
                return periodB.compareTo(periodA);
            });
            
            return result;
        } catch (Exception e) {
            log.error("获取项目趋势失败", e);
            throw new RuntimeException("获取项目趋势失败: " + e.getMessage(), e);
        }
    }
}
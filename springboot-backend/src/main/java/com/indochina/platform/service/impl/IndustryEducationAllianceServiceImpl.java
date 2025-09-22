package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.IndustryEducationAlliance;
import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.mapper.IndustryEducationAllianceMapper;
import com.indochina.platform.service.IndustryEducationAllianceService;
import com.indochina.platform.service.UserService;
import com.indochina.platform.service.AllianceMemberService;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 产教联盟业务逻辑实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IndustryEducationAllianceServiceImpl extends BaseServiceImpl<IndustryEducationAllianceMapper, IndustryEducationAlliance> implements IndustryEducationAllianceService {

    private final UserService userService;
    private final AllianceMemberService allianceMemberService;

    @Override
    public IPage<IndustryEducationAlliance> getAlliancePage(Page<IndustryEducationAlliance> page, String name, 
                                                           String allianceType, String allianceScale, String mainField, 
                                                           String status, Boolean ownerOnly, Long currentUserId) {
        
        LambdaQueryWrapper<IndustryEducationAlliance> wrapper = new LambdaQueryWrapper<>();
        
        // 基本条件查询
        wrapper.like(StringUtils.hasText(name), IndustryEducationAlliance::getName, name)
               .eq(StringUtils.hasText(status), IndustryEducationAlliance::getStatus, status);
        
        // 注意：以下字段需要在实体类中定义
        // .eq(StringUtils.hasText(allianceType), IndustryEducationAlliance::getAllianceType, allianceType)
        // .eq(StringUtils.hasText(allianceScale), IndustryEducationAlliance::getAllianceScale, allianceScale)
        // .eq(StringUtils.hasText(mainField), IndustryEducationAlliance::getMainField, mainField)
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            // 只查询自己拥有的数据
            wrapper.and(w -> w.eq(IndustryEducationAlliance::getOwnerUserId, currentUserId)
                             .or()
                             .eq(IndustryEducationAlliance::getCreateBy, currentUserId));
        }
        
        // 排序
        wrapper.orderByDesc(IndustryEducationAlliance::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public IndustryEducationAlliance getAllianceById(Long id, Long currentUserId) {
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createAlliance(IndustryEducationAlliance alliance, Long currentUserId) {
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        // 设置创建信息
        alliance.setCreateBy(currentUserId);
        alliance.setCreateTime(LocalDateTime.now());
        
        // 根据用户类型设置所属用户
        if (UserType.CHINA_COMPANY.equals(currentUser.getUserType()) || 
            UserType.INDONESIA_UNIVERSITY.equals(currentUser.getUserType()) ||
            UserType.ADMIN.equals(currentUser.getUserType()) || 
            UserType.SUPER_ADMIN.equals(currentUser.getUserType())) {
            
            // 设置数据归属
            if (alliance.getOwnerUserId() == null) {
                if (!UserType.ADMIN.equals(currentUser.getUserType()) && 
                    !UserType.SUPER_ADMIN.equals(currentUser.getUserType())) {
                    alliance.setOwnerUserId(currentUserId);
                }
            }
        } else {
            throw new AccessDeniedException("您没有权限创建产教联盟信息");
        }
        
        // 默认设置为活跃状态
        if (alliance.getStatus() == null) {
            alliance.setStatus("active");
        }
        
        // 成员数量和项目数量通过后端代码统计，不需要初始化
        
        return this.save(alliance);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAlliance(IndustryEducationAlliance alliance, Long currentUserId) {
        // 检查数据权限
        if (!hasPermission(alliance.getId(), currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此产教联盟信息");
        }
        
        // 设置更新信息
        alliance.setUpdateBy(currentUserId);
        alliance.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(alliance);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteAlliance(Long id, Long currentUserId) {
        // 检查数据权限
        if (!hasPermission(id, currentUserId)) {
            throw new AccessDeniedException("您没有权限删除此产教联盟信息");
        }
        
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteAlliances(List<Long> ids, Long currentUserId) {
        // 检查所有数据的权限
        for (Long id : ids) {
            if (!hasPermission(id, currentUserId)) {
                throw new AccessDeniedException("您没有权限删除部分产教联盟信息");
            }
        }
        
        return this.removeByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean transferOwnership(Long allianceId, Long newOwnerId, Long currentUserId) {
        // 检查权限
        if (!hasPermission(allianceId, currentUserId)) {
            throw new AccessDeniedException("您没有权限转移此产教联盟的所有权");
        }
        
        // 检查新拥有者是否存在
        User newOwner = userService.getById(newOwnerId);
        if (newOwner == null) {
            throw new IllegalArgumentException("新拥有者不存在");
        }
        
        LambdaUpdateWrapper<IndustryEducationAlliance> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(IndustryEducationAlliance::getId, allianceId)
               .set(IndustryEducationAlliance::getOwnerUserId, newOwnerId)
               .set(IndustryEducationAlliance::getUpdateBy, currentUserId)
               .set(IndustryEducationAlliance::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAllianceStatus(Long allianceId, String status, Long currentUserId) {
        // 检查权限
        if (!hasPermission(allianceId, currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此产教联盟的状态");
        }
        
        LambdaUpdateWrapper<IndustryEducationAlliance> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(IndustryEducationAlliance::getId, allianceId)
               .set(IndustryEducationAlliance::getStatus, status)
               .set(IndustryEducationAlliance::getUpdateBy, currentUserId)
               .set(IndustryEducationAlliance::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateAllianceStatus(List<Long> ids, String status, Long currentUserId) {
        // 检查所有数据的权限
        for (Long id : ids) {
            if (!hasPermission(id, currentUserId)) {
                throw new AccessDeniedException("您没有权限修改部分产教联盟的状态");
            }
        }
        
        LambdaUpdateWrapper<IndustryEducationAlliance> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(IndustryEducationAlliance::getId, ids)
               .set(IndustryEducationAlliance::getStatus, status)
               .set(IndustryEducationAlliance::getUpdateBy, currentUserId)
               .set(IndustryEducationAlliance::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    public Object getStatistics(Long currentUserId, Boolean ownerOnly) {
        // 获取联盟成员统计数据（固定联盟ID为1，因为小程序只关注主联盟的成员统计）
        Object memberStats = allianceMemberService.getStatistics(1L, currentUserId, ownerOnly);
        
        if (memberStats instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> memberStatsMap = (Map<String, Object>) memberStats;
            
            // 获取类型统计数据
            @SuppressWarnings("unchecked")
            Map<String, Long> typeStats = (Map<String, Long>) memberStatsMap.get("typeStats");
            
            // 构建前端期望的数据格式
            Map<String, Object> statistics = new HashMap<>();
            
            if (typeStats != null) {
                // 映射到前端期望的字段名
                statistics.put("chinaUniversities", typeStats.getOrDefault("china_university", 0L));
                statistics.put("indoUniversities", typeStats.getOrDefault("indonesia_university", 0L));
                statistics.put("chinaCompanies", typeStats.getOrDefault("china_company", 0L));
            } else {
                // 如果没有统计数据，返回默认值
                statistics.put("chinaUniversities", 0L);
                statistics.put("indoUniversities", 0L);
                statistics.put("chinaCompanies", 0L);
            }
            
            // 保留原有的总数统计
            statistics.put("totalCount", memberStatsMap.get("totalCount"));
            
            return statistics;
        }
        
        // 如果获取成员统计失败，返回默认数据
        Map<String, Object> defaultStats = new HashMap<>();
        defaultStats.put("chinaUniversities", 0L);
        defaultStats.put("indoUniversities", 0L);
        defaultStats.put("chinaCompanies", 0L);
        defaultStats.put("totalCount", 0L);
        
        return defaultStats;
    }

    @Override
    public boolean hasPermission(Long allianceId, Long currentUserId) {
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
        
        // 获取联盟信息
        IndustryEducationAlliance alliance = this.getById(allianceId);
        if (alliance == null) {
            return false;
        }
        
        // 检查是否为数据拥有者或创建者
        return Objects.equals(alliance.getOwnerUserId(), currentUserId) || 
               Objects.equals(alliance.getCreateBy(), currentUserId);
    }



    @Override
    public byte[] exportToExcel(Map<String, Object> queryParams) {
        try {
            // 获取所有联盟数据
            List<IndustryEducationAlliance> alliances = this.list();
            
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("产教联盟信息");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID", "联盟名称", "英文名称", "联盟简介", "Logo URL", "官网地址", 
                "联盟使命", "联盟愿景", "联盟状态", "创建时间"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 填充数据行
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < alliances.size(); i++) {
                IndustryEducationAlliance alliance = alliances.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(alliance.getId() != null ? alliance.getId() : 0);
                row.createCell(1).setCellValue(alliance.getName() != null ? alliance.getName() : "");
                row.createCell(2).setCellValue(alliance.getEnglishName() != null ? alliance.getEnglishName() : "");
                row.createCell(3).setCellValue(alliance.getDescription() != null ? alliance.getDescription() : "");
                row.createCell(4).setCellValue(alliance.getLogoUrl() != null ? alliance.getLogoUrl() : "");
                row.createCell(5).setCellValue(alliance.getWebsite() != null ? alliance.getWebsite() : "");
                row.createCell(6).setCellValue(alliance.getMission() != null ? alliance.getMission() : "");
                row.createCell(7).setCellValue(alliance.getVision() != null ? alliance.getVision() : "");
                row.createCell(8).setCellValue(alliance.getStatus() != null ? alliance.getStatus() : "");
                row.createCell(9).setCellValue(alliance.getCreateTime() != null ? alliance.getCreateTime().format(formatter) : "");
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
                    IndustryEducationAlliance alliance = new IndustryEducationAlliance();
                    alliance.setName(getCellValue(row.getCell(1)));
                    alliance.setEnglishName(getCellValue(row.getCell(2)));
                    alliance.setDescription(getCellValue(row.getCell(3)));
                    alliance.setLogoUrl(getCellValue(row.getCell(4)));
                    alliance.setWebsite(getCellValue(row.getCell(5)));
                    alliance.setMission(getCellValue(row.getCell(6)));
                    alliance.setVision(getCellValue(row.getCell(7)));
                    
                    if (createAlliance(alliance, currentUserId)) {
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
            Sheet sheet = workbook.createSheet("产教联盟导入模板");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID(导入时忽略)", "联盟名称*", "英文名称", "联盟简介", "Logo URL", "官网地址", 
                "联盟使命", "联盟愿景", "联盟状态", "创建时间(自动生成)"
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
}
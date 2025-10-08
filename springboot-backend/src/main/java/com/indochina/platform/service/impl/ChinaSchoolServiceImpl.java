package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.ChinaSchool;
import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.mapper.ChinaSchoolMapper;
import com.indochina.platform.service.ChinaSchoolService;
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 中国高校业务逻辑实现类
 */
@Slf4j
@Service("chinaSchoolService")
@RequiredArgsConstructor
public class ChinaSchoolServiceImpl extends BaseServiceImpl<ChinaSchoolMapper, ChinaSchool> implements ChinaSchoolService {

    private final UserService userService;

    @Override
    public IPage<ChinaSchool> getSchoolPage(Page<ChinaSchool> page, String name, String level, String type,
                                           String province, String city, String allianceStatus,
                                           Boolean ownerOnly, Long currentUserId, Boolean maskSensitive) {
        
        LambdaQueryWrapper<ChinaSchool> wrapper = new LambdaQueryWrapper<>();
        
        // 基本条件查询
        wrapper.like(StringUtils.hasText(name), ChinaSchool::getName, name)
               .eq(StringUtils.hasText(level), ChinaSchool::getLevel, level)
               .eq(StringUtils.hasText(type), ChinaSchool::getType, type)
               .eq(StringUtils.hasText(province), ChinaSchool::getProvince, province)
               .eq(StringUtils.hasText(city), ChinaSchool::getCity, city)
               .eq(StringUtils.hasText(allianceStatus), ChinaSchool::getAllianceStatus, allianceStatus);
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            // 只查询自己拥有的数据
            wrapper.and(w -> w.eq(ChinaSchool::getOwnerUserId, currentUserId)
                             .or()
                             .eq(ChinaSchool::getCreateBy, currentUserId));
        }
        
        // 排序
        wrapper.orderByDesc(ChinaSchool::getCreateTime);
        
        IPage<ChinaSchool> result = this.page(page, wrapper);
        
        // 添加调试日志
        log.info("查询到的学校数量: {}", result.getRecords().size());
        if (!result.getRecords().isEmpty()) {
            ChinaSchool firstSchool = result.getRecords().get(0);
            log.info("第一个学校的联合培养需求: {}", firstSchool.getJointTrainingNeeds());
        }
        
        // 敏感信息脱敏
        if (maskSensitive != null && maskSensitive) {
            result.getRecords().forEach(school -> maskSensitiveInfo(school, currentUserId));
        }
        
        return result;
    }

    @Override
    public ChinaSchool getSchoolById(Long id, Long currentUserId, Boolean maskSensitive) {
        ChinaSchool school = this.getById(id);
        if (school == null) {
            return null;
        }
        
        // 敏感信息脱敏
        if (maskSensitive != null && maskSensitive) {
            school = maskSensitiveInfo(school, currentUserId);
        }
        
        return school;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createSchool(ChinaSchool school, Long currentUserId) {
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        log.info("创建中国高校 - 用户ID: {}, 用户类型: {}", currentUserId, currentUser.getUserType());
        
        // 设置创建信息
        school.setCreateBy(currentUserId);
        school.setCreateTime(LocalDateTime.now());
        
        // 根据用户类型设置所属用户
        if (UserType.CHINA_UNIVERSITY.equals(currentUser.getUserType()) || 
            UserType.ADMIN.equals(currentUser.getUserType()) || 
            UserType.SUPER_ADMIN.equals(currentUser.getUserType())) {
            
            log.info("权限检查通过 - 用户类型: {}", currentUser.getUserType());
            
            // 中国高校用户创建的数据归属于自己，管理员创建的数据可以指定归属
            if (school.getOwnerUserId() == null) {
                if (UserType.CHINA_UNIVERSITY.equals(currentUser.getUserType())) {
                    school.setOwnerUserId(currentUserId);
                }
            }
        } else {
            log.error("权限检查失败 - 用户类型: {}", currentUser.getUserType());
            throw new AccessDeniedException("您没有权限创建中国高校信息");
        }
        
        // 默认设置为未入盟
        if (school.getAllianceStatus() == null) {
            school.setNotJoined();
        }
        
        return this.save(school);
    }

    /**
     * 前台用户创建学校（要求用户必须登录）
     * @param school 学校信息
     * @param currentUserId 当前登录用户ID（不能为null）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createSchoolForFrontend(ChinaSchool school, Long currentUserId) {
        if (currentUserId == null) {
            throw new IllegalArgumentException("用户未登录，无法创建学校信息");
        }
        
        log.info("前端创建中国高校 - 用户ID: {}", currentUserId);
        
        // 设置创建信息
        school.setCreateBy(currentUserId);
        school.setCreateTime(LocalDateTime.now());
        
        // 设置当前登录用户为学校所有者
        school.setOwnerUserId(currentUserId);
        
        // 默认设置为未入盟
        if (school.getAllianceStatus() == null) {
            school.setNotJoined();
        }
        
        return this.save(school);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSchool(ChinaSchool school, Long currentUserId) {
        // 检查数据权限
        if (!hasPermission(school.getId(), currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此高校信息");
        }
        
        // 设置更新信息
        school.setUpdateBy(currentUserId);
        school.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(school);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteSchool(Long id, Long currentUserId) {
        // 检查数据权限
        if (!hasPermission(id, currentUserId)) {
            throw new AccessDeniedException("您没有权限删除此高校信息");
        }
        
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteSchools(List<Long> ids, Long currentUserId) {
        // 检查所有数据的权限
        for (Long id : ids) {
            if (!hasPermission(id, currentUserId)) {
                throw new AccessDeniedException("您没有权限删除部分高校信息");
            }
        }
        
        return this.removeByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean transferOwnership(Long schoolId, Long newOwnerId, Long currentUserId) {
        // 检查权限
        if (!hasPermission(schoolId, currentUserId)) {
            throw new AccessDeniedException("您没有权限转移此高校的所有权");
        }
        
        // 检查新拥有者是否存在且为中国高校用户
        User newOwner = userService.getById(newOwnerId);
        if (newOwner == null || !UserType.CHINA_UNIVERSITY.equals(newOwner.getUserType())) {
            throw new IllegalArgumentException("新拥有者必须是中国高校用户");
        }
        
        LambdaUpdateWrapper<ChinaSchool> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ChinaSchool::getId, schoolId)
               .set(ChinaSchool::getOwnerUserId, newOwnerId)
               .set(ChinaSchool::getUpdateBy, currentUserId)
               .set(ChinaSchool::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAllianceStatus(Long schoolId, String allianceStatus, Long currentUserId) {
        // 检查权限
        if (!hasPermission(schoolId, currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此高校的入盟状态");
        }
        
        LambdaUpdateWrapper<ChinaSchool> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(ChinaSchool::getId, schoolId)
               .set(ChinaSchool::getAllianceStatus, allianceStatus)
               .set(ChinaSchool::getUpdateBy, currentUserId)
               .set(ChinaSchool::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateAllianceStatus(List<Long> ids, String allianceStatus, Long currentUserId) {
        // 检查所有数据的权限
        for (Long id : ids) {
            if (!hasPermission(id, currentUserId)) {
                throw new AccessDeniedException("您没有权限修改部分高校的入盟状态");
            }
        }
        
        LambdaUpdateWrapper<ChinaSchool> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(ChinaSchool::getId, ids)
               .set(ChinaSchool::getAllianceStatus, allianceStatus)
               .set(ChinaSchool::getUpdateBy, currentUserId)
               .set(ChinaSchool::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    public Object getStatistics(Long currentUserId, Boolean ownerOnly) {
        LambdaQueryWrapper<ChinaSchool> wrapper = new LambdaQueryWrapper<>();
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            wrapper.and(w -> w.eq(ChinaSchool::getOwnerUserId, currentUserId)
                             .or()
                             .eq(ChinaSchool::getCreateBy, currentUserId));
        }
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 总数统计
        Long total = this.count(wrapper);
        statistics.put("total", total);
        
        // 按入盟状态统计
        LambdaQueryWrapper<ChinaSchool> joinedWrapper = wrapper.clone().eq(ChinaSchool::getAllianceStatus, "joined");
        Long joinedCount = this.count(joinedWrapper);
        statistics.put("joinedCount", joinedCount);
        statistics.put("notJoinedCount", total - joinedCount);
        
        // 按办学层次统计
        List<Map<String, Object>> levelStats = baseMapper.selectLevelStats(
            ownerOnly != null && ownerOnly && currentUserId != null ? currentUserId : null
        );
        statistics.put("levelStats", levelStats);
        
        // 按省份统计
        List<Map<String, Object>> provinceStats = baseMapper.selectProvinceStats(
            ownerOnly != null && ownerOnly && currentUserId != null ? currentUserId : null
        );
        statistics.put("provinceStats", provinceStats);
        
        return statistics;
    }

    @Override
    public boolean hasPermission(Long schoolId, Long currentUserId) {
        if (currentUserId == null) {
            return false;
        }
        
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            return false;
        }
        
        // 管理员和超级管理员有全部权限
        UserType userType = currentUser.getUserType();
        if (UserType.ADMIN.equals(userType) || UserType.SUPER_ADMIN.equals(userType)) {
            return true;
        }
        
        // 获取高校信息
        ChinaSchool school = this.getById(schoolId);
        if (school == null) {
            return false;
        }
        
        // 检查是否为数据拥有者
        return school.isOwnedBy(currentUserId);
    }

    @Override
    public ChinaSchool maskSensitiveInfo(ChinaSchool school, Long currentUserId) {
        if (school == null) {
            return null;
        }
        
        // 如果是数据拥有者或管理员，不需要脱敏
        if (hasPermission(school.getId(), currentUserId)) {
            return school;
        }
        
        // 创建副本进行脱敏
        ChinaSchool maskedSchool = new ChinaSchool();
        maskedSchool.setId(school.getId());
        maskedSchool.setName(school.getName());
        maskedSchool.setEnglishName(school.getEnglishName());
        maskedSchool.setLevel(school.getLevel());
        maskedSchool.setType(school.getType());
        maskedSchool.setDescription(school.getDescription());
        maskedSchool.setLogoUrl(school.getLogoUrl());
        maskedSchool.setWebsite(school.getWebsite());
        maskedSchool.setOverseasNeeds(school.getOverseasNeeds());
        maskedSchool.setCooperationProjects(school.getCooperationProjects());
        maskedSchool.setJointTrainingNeeds(school.getJointTrainingNeeds());
        maskedSchool.setProvince(school.getProvince());
        maskedSchool.setCity(school.getCity());
        maskedSchool.setAddress(school.getAddress());
        maskedSchool.setAllianceStatus(school.getAllianceStatus());
        maskedSchool.setCreateTime(school.getCreateTime());
        maskedSchool.setUpdateTime(school.getUpdateTime());
        
        // 脱敏敏感信息
        maskedSchool.setContactName(school.getMaskedContactName());
        maskedSchool.setContactPosition("***");
        maskedSchool.setContactPhone(school.getMaskedContactPhone());
        maskedSchool.setContactEmail(school.getMaskedContactEmail());
        maskedSchool.setContactAddress("***");
        
        return maskedSchool;
    }

    @Override
    public byte[] exportToExcel(String name, String level, String type, String province, String city,
                               String allianceStatus, Boolean ownerOnly, Long currentUserId, Boolean maskSensitive) throws Exception {
        
        // 构建查询条件
        LambdaQueryWrapper<ChinaSchool> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), ChinaSchool::getName, name)
               .eq(StringUtils.hasText(level), ChinaSchool::getLevel, level)
               .eq(StringUtils.hasText(type), ChinaSchool::getType, type)
               .eq(StringUtils.hasText(province), ChinaSchool::getProvince, province)
               .eq(StringUtils.hasText(city), ChinaSchool::getCity, city)
               .eq(StringUtils.hasText(allianceStatus), ChinaSchool::getAllianceStatus, allianceStatus);
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            wrapper.and(w -> w.eq(ChinaSchool::getOwnerUserId, currentUserId)
                             .or()
                             .eq(ChinaSchool::getCreateBy, currentUserId));
        }
        
        wrapper.orderByDesc(ChinaSchool::getCreateTime);
        
        List<ChinaSchool> schools = this.list(wrapper);
        
        // 敏感信息脱敏
        if (maskSensitive != null && maskSensitive) {
            schools = schools.stream()
                    .map(school -> maskSensitiveInfo(school, currentUserId))
                    .collect(Collectors.toList());
        }
        
        // 创建Excel工作簿
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("中国高校数据");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID", "高校名称", "英文名称", "办学层次", "办学类型", "高校简介", 
                "Logo URL", "官网地址", "出海需求", "合作项目", "联合培养需求", "所在省份", "所在城市", 
                "详细地址", "联系人姓名", "联系人职位", "联系人电话", "联系人邮箱", 
                "联系人地址", "入盟状态", "创建时间", "更新时间"
            };
            
            // 设置标题样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // 填充数据
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < schools.size(); i++) {
                ChinaSchool school = schools.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(school.getId() != null ? school.getId() : 0);
                row.createCell(1).setCellValue(school.getName() != null ? school.getName() : "");
                row.createCell(2).setCellValue(school.getEnglishName() != null ? school.getEnglishName() : "");
                row.createCell(3).setCellValue(school.getLevel() != null ? school.getLevel() : "");
                row.createCell(4).setCellValue(school.getType() != null ? school.getType() : "");
                row.createCell(5).setCellValue(school.getDescription() != null ? school.getDescription() : "");
                row.createCell(6).setCellValue(school.getLogoUrl() != null ? school.getLogoUrl() : "");
                row.createCell(7).setCellValue(school.getWebsite() != null ? school.getWebsite() : "");
                row.createCell(8).setCellValue(school.getOverseasNeeds() != null ? school.getOverseasNeeds() : "");
                row.createCell(9).setCellValue(school.getCooperationProjects() != null ? school.getCooperationProjects() : "");
                row.createCell(10).setCellValue(school.getJointTrainingNeeds() != null ? school.getJointTrainingNeeds() : "");
                row.createCell(11).setCellValue(school.getProvince() != null ? school.getProvince() : "");
                row.createCell(12).setCellValue(school.getCity() != null ? school.getCity() : "");
                row.createCell(13).setCellValue(school.getAddress() != null ? school.getAddress() : "");
                row.createCell(14).setCellValue(school.getContactName() != null ? school.getContactName() : "");
                row.createCell(15).setCellValue(school.getContactPosition() != null ? school.getContactPosition() : "");
                row.createCell(16).setCellValue(school.getContactPhone() != null ? school.getContactPhone() : "");
                row.createCell(17).setCellValue(school.getContactEmail() != null ? school.getContactEmail() : "");
                row.createCell(18).setCellValue(school.getContactAddress() != null ? school.getContactAddress() : "");
                row.createCell(19).setCellValue(school.getAllianceStatus() != null ? school.getAllianceStatus() : "");
                row.createCell(20).setCellValue(school.getCreateTime() != null ? school.getCreateTime().format(formatter) : "");
                row.createCell(21).setCellValue(school.getUpdateTime() != null ? school.getUpdateTime().format(formatter) : "");
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 输出到字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importFromExcel(MultipartFile file, Long currentUserId) throws Exception {
        
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int errorCount = 0;
        
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            
            // 跳过标题行
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    ChinaSchool school = new ChinaSchool();
                    
                    // 读取数据
                    school.setName(getCellStringValue(row.getCell(1)));
                    school.setEnglishName(getCellStringValue(row.getCell(2)));
                    school.setLevel(getCellStringValue(row.getCell(3)));
                    school.setType(getCellStringValue(row.getCell(4)));
                    school.setDescription(getCellStringValue(row.getCell(5)));
                    school.setLogoUrl(getCellStringValue(row.getCell(6)));
                    school.setWebsite(getCellStringValue(row.getCell(7)));
                    school.setOverseasNeeds(getCellStringValue(row.getCell(8)));
                    school.setCooperationProjects(getCellStringValue(row.getCell(9)));
                    school.setJointTrainingNeeds(getCellStringValue(row.getCell(10)));
                    school.setProvince(getCellStringValue(row.getCell(11)));
                    school.setCity(getCellStringValue(row.getCell(12)));
                    school.setAddress(getCellStringValue(row.getCell(13)));
                    school.setContactName(getCellStringValue(row.getCell(14)));
                    school.setContactPosition(getCellStringValue(row.getCell(15)));
                    school.setContactPhone(getCellStringValue(row.getCell(16)));
                    school.setContactEmail(getCellStringValue(row.getCell(17)));
                    school.setContactAddress(getCellStringValue(row.getCell(18)));
                    school.setAllianceStatus(getCellStringValue(row.getCell(19)));
                    
                    // 数据验证
                    if (!StringUtils.hasText(school.getName())) {
                        errors.add("第" + (i + 1) + "行：高校名称不能为空");
                        errorCount++;
                        continue;
                    }
                    
                    // 检查是否已存在同名高校
                    LambdaQueryWrapper<ChinaSchool> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(ChinaSchool::getName, school.getName());
                    if (this.count(wrapper) > 0) {
                        errors.add("第" + (i + 1) + "行：高校名称已存在 - " + school.getName());
                        errorCount++;
                        continue;
                    }
                    
                    // 设置默认值
                    if (!StringUtils.hasText(school.getAllianceStatus())) {
                        school.setNotJoined();
                    }
                    
                    // 创建高校
                    if (createSchool(school, currentUserId)) {
                        successCount++;
                    } else {
                        errors.add("第" + (i + 1) + "行：保存失败 - " + school.getName());
                        errorCount++;
                    }
                    
                } catch (Exception e) {
                    errors.add("第" + (i + 1) + "行：处理异常 - " + e.getMessage());
                    errorCount++;
                }
            }
        }
        
        result.put("successCount", successCount);
        result.put("errorCount", errorCount);
        result.put("errors", errors);
        result.put("message", String.format("导入完成：成功 %d 条，失败 %d 条", successCount, errorCount));
        
        return result;
    }

    @Override
    public byte[] generateImportTemplate() throws Exception {
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("中国高校导入模板");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID(导入时忽略)", "高校名称*", "英文名称", "办学层次", "办学类型", "高校简介", 
                "Logo URL", "官网地址", "出海需求", "合作项目", "联合培养需求", "所在省份", "所在城市", 
                "详细地址", "联系人姓名", "联系人职位", "联系人电话", "联系人邮箱", 
                "联系人地址", "入盟状态", "创建时间(导入时忽略)", "更新时间(导入时忽略)"
            };
            
            // 设置标题样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // 添加示例数据
            Row exampleRow = sheet.createRow(1);
            String[] examples = {
                "1", "示例大学", "Example University", "本科", "综合", "这是一所示例大学", 
                "https://example.com/logo.png", "https://example.edu.cn", "国际合作交流", "产教融合项目", 
                "双学位项目、交换生项目", "北京市", "海淀区", "北京市海淀区示例路123号", "张三", "国际合作处处长", 
                "010-12345678", "zhangsan@example.edu.cn", "北京市海淀区示例路123号", "not_joined", 
                "2024-01-01 00:00:00", "2024-01-01 00:00:00"
            };
            
            CellStyle exampleStyle = workbook.createCellStyle();
            exampleStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
            exampleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            for (int i = 0; i < examples.length; i++) {
                Cell cell = exampleRow.createCell(i);
                cell.setCellValue(examples[i]);
                cell.setCellStyle(exampleStyle);
            }
            
            // 添加说明行
            Row noteRow = sheet.createRow(3);
            Cell noteCell = noteRow.createCell(0);
            noteCell.setCellValue("说明：");
            
            Row note1Row = sheet.createRow(4);
            Cell note1Cell = note1Row.createCell(0);
            note1Cell.setCellValue("1. 带*号的字段为必填项");
            
            Row note2Row = sheet.createRow(5);
            Cell note2Cell = note2Row.createCell(0);
            note2Cell.setCellValue("2. 入盟状态可选值：joined(已入盟)、not_joined(未入盟)");
            
            Row note3Row = sheet.createRow(6);
            Cell note3Cell = note3Row.createCell(0);
            note3Cell.setCellValue("3. 办学层次可选值：本科、高职、技师学院等");
            
            Row note4Row = sheet.createRow(7);
            Cell note4Cell = note4Row.createCell(0);
            note4Cell.setCellValue("4. 办学类型可选值：综合、理工、财经、师范、医学、农林、艺术、语言等");
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 输出到字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
    
    /**
     * 获取单元格字符串值
     */
    private String getCellStringValue(Cell cell) {
        if (cell == null) {
            return null;
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }
}
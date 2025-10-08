package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.IndonesiaSchool;
import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.mapper.IndonesiaSchoolMapper;
import com.indochina.platform.service.IndonesiaSchoolService;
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
 * 印尼高校业务逻辑实现类
 */
@Slf4j
@Service("indonesiaSchoolService")
@RequiredArgsConstructor
public class IndonesiaSchoolServiceImpl extends BaseServiceImpl<IndonesiaSchoolMapper, IndonesiaSchool> implements IndonesiaSchoolService {

    private final UserService userService;

    @Override
    public List<IndonesiaSchool> getAllSchools(String name, String schoolNature, String cooperationNeeds, 
                                              String location, String allianceStatus, Boolean ownerOnly, 
                                              Long currentUserId, Boolean maskSensitive) {
        
        LambdaQueryWrapper<IndonesiaSchool> wrapper = new LambdaQueryWrapper<>();
        
        // 基本条件查询
        wrapper.like(StringUtils.hasText(name), IndonesiaSchool::getName, name)
               .eq(StringUtils.hasText(schoolNature), IndonesiaSchool::getSchoolNature, schoolNature)
               .eq(StringUtils.hasText(cooperationNeeds), IndonesiaSchool::getCooperationNeeds, cooperationNeeds)
               .eq(StringUtils.hasText(location), IndonesiaSchool::getLocation, location)
               .eq(StringUtils.hasText(allianceStatus), IndonesiaSchool::getAllianceStatus, allianceStatus);
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            // 只查询自己拥有的数据
            wrapper.and(w -> w.eq(IndonesiaSchool::getOwnerUserId, currentUserId)
                             .or()
                             .eq(IndonesiaSchool::getCreateBy, currentUserId));
        }
        
        // 排序
        wrapper.orderByDesc(IndonesiaSchool::getCreateTime);
        
        List<IndonesiaSchool> result = this.list(wrapper);
        
        // 敏感信息脱敏
        if (maskSensitive != null && maskSensitive) {
            result = result.stream()
                    .map(school -> maskSensitiveInfo(school, currentUserId))
                    .collect(Collectors.toList());
        }
        
        return result;
    }

    @Override
    public IPage<IndonesiaSchool> getSchoolPage(Page<IndonesiaSchool> page, String name, String schoolNature,
                                               String cooperationNeeds, String location, String allianceStatus,
                                               Boolean ownerOnly, Long currentUserId, Boolean maskSensitive) {
        
        LambdaQueryWrapper<IndonesiaSchool> wrapper = new LambdaQueryWrapper<>();
        
        // 基本条件查询
        wrapper.like(StringUtils.hasText(name), IndonesiaSchool::getName, name)
               .eq(StringUtils.hasText(schoolNature), IndonesiaSchool::getSchoolNature, schoolNature)
               .eq(StringUtils.hasText(cooperationNeeds), IndonesiaSchool::getCooperationNeeds, cooperationNeeds)
               .eq(StringUtils.hasText(location), IndonesiaSchool::getLocation, location)
               .eq(StringUtils.hasText(allianceStatus), IndonesiaSchool::getAllianceStatus, allianceStatus);
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            // 只查询自己拥有的数据
            wrapper.and(w -> w.eq(IndonesiaSchool::getOwnerUserId, currentUserId)
                             .or()
                             .eq(IndonesiaSchool::getCreateBy, currentUserId));
        }
        
        // 排序
        wrapper.orderByDesc(IndonesiaSchool::getCreateTime);
        
        IPage<IndonesiaSchool> result = this.page(page, wrapper);
        
        // 敏感信息脱敏
        if (maskSensitive != null && maskSensitive) {
            List<IndonesiaSchool> maskedRecords = result.getRecords().stream()
                    .map(school -> maskSensitiveInfo(school, currentUserId))
                    .collect(Collectors.toList());
            result.setRecords(maskedRecords);
        }
        
        return result;
    }

    @Override
    public IndonesiaSchool getSchoolById(Long id, Long currentUserId, Boolean maskSensitive) {
        IndonesiaSchool school = this.getById(id);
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
    public boolean createSchool(IndonesiaSchool school, Long currentUserId) {
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        // 设置创建信息
        school.setCreateBy(currentUserId);
        school.setCreateTime(LocalDateTime.now());
        
        // 根据用户类型设置所属用户
        if (UserType.INDONESIA_UNIVERSITY.equals(currentUser.getUserType()) || 
            UserType.ADMIN.equals(currentUser.getUserType()) || 
            UserType.SUPER_ADMIN.equals(currentUser.getUserType())) {
            
            // 印尼高校用户创建的数据归属于自己，管理员创建的数据可以指定归属
            if (school.getOwnerUserId() == null) {
                if (UserType.INDONESIA_UNIVERSITY.equals(currentUser.getUserType())) {
                    school.setOwnerUserId(currentUserId);
                }
            }
        } else {
            throw new AccessDeniedException("您没有权限创建印尼高校信息");
        }
        
        // 默认设置为未入盟
        if (school.getAllianceStatus() == null) {
            school.setNotJoined();
        }
        
        return this.save(school);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSchool(IndonesiaSchool school, Long currentUserId) {
        // 检查数据权限
        if (!hasPermission(school.getId(), currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此高校信息");
        }
        
        // 规范化可能导致数据库 JSON 字段错误的值
        if (school.getPhotos() != null && school.getPhotos().trim().isEmpty()) {
            school.setPhotos(null);
        }
        if (school.getMajorPrograms() != null && school.getMajorPrograms().trim().isEmpty()) {
            school.setMajorPrograms(null);
        }
        if (school.getCooperationPrograms() != null && school.getCooperationPrograms().trim().isEmpty()) {
            school.setCooperationPrograms(null);
        }
        
        // 设置更新信息
        school.setUpdateBy(currentUserId);
        school.setUpdateTime(LocalDateTime.now());
        
        try {
            return this.updateById(school);
        } catch (Exception e) {
            log.error("更新印尼高校失败，ID: {}，错误: {}", school.getId(), e.getMessage(), e);
            throw e;
        }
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
        
        // 检查新拥有者是否存在且为印尼高校用户
        User newOwner = userService.getById(newOwnerId);
        if (newOwner == null || !UserType.INDONESIA_UNIVERSITY.equals(newOwner.getUserType())) {
            throw new IllegalArgumentException("新拥有者必须是印尼高校用户");
        }
        
        LambdaUpdateWrapper<IndonesiaSchool> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(IndonesiaSchool::getId, schoolId)
               .set(IndonesiaSchool::getOwnerUserId, newOwnerId)
               .set(IndonesiaSchool::getUpdateBy, currentUserId)
               .set(IndonesiaSchool::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAllianceStatus(Long schoolId, String allianceStatus, Long currentUserId) {
        // 检查权限
        if (!hasPermission(schoolId, currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此高校的入盟状态");
        }
        
        LambdaUpdateWrapper<IndonesiaSchool> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(IndonesiaSchool::getId, schoolId)
               .set(IndonesiaSchool::getAllianceStatus, allianceStatus)
               .set(IndonesiaSchool::getUpdateBy, currentUserId)
               .set(IndonesiaSchool::getUpdateTime, LocalDateTime.now());
        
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
        
        LambdaUpdateWrapper<IndonesiaSchool> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(IndonesiaSchool::getId, ids)
               .set(IndonesiaSchool::getAllianceStatus, allianceStatus)
               .set(IndonesiaSchool::getUpdateBy, currentUserId)
               .set(IndonesiaSchool::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    public Object getStatistics(Long currentUserId, Boolean ownerOnly) {
        LambdaQueryWrapper<IndonesiaSchool> wrapper = new LambdaQueryWrapper<>();
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            wrapper.and(w -> w.eq(IndonesiaSchool::getOwnerUserId, currentUserId)
                             .or()
                             .eq(IndonesiaSchool::getCreateBy, currentUserId));
        }
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 总数统计
        Long total = this.count(wrapper);
        statistics.put("total", total);
        
        // 按入盟状态统计
        LambdaQueryWrapper<IndonesiaSchool> joinedWrapper = wrapper.clone().eq(IndonesiaSchool::getAllianceStatus, "joined");
        Long joinedCount = this.count(joinedWrapper);
        statistics.put("joinedCount", joinedCount);
        statistics.put("notJoinedCount", total - joinedCount);
        
        // 按学校性质统计
        List<Map<String, Object>> natureStats = baseMapper.selectNatureStats(
            ownerOnly ? currentUserId : null
        );
        statistics.put("natureStats", natureStats);
        
        // 按地理位置统计
        List<Map<String, Object>> locationStats = baseMapper.selectLocationStats(
            ownerOnly ? currentUserId : null
        );
        statistics.put("locationStats", locationStats);
        
        // 按合作需求统计
        List<Map<String, Object>> cooperationStats = baseMapper.selectCooperationStats(
            ownerOnly ? currentUserId : null
        );
        statistics.put("cooperationStats", cooperationStats);
        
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
        IndonesiaSchool school = this.getById(schoolId);
        if (school == null) {
            return false;
        }
        
        // 检查是否为数据拥有者
        return school.isOwnedBy(currentUserId);
    }

    @Override
    public IndonesiaSchool maskSensitiveInfo(IndonesiaSchool school, Long currentUserId) {
        if (school == null) {
            return null;
        }
        
        // 如果是数据拥有者或管理员，不需要脱敏
        if (hasPermission(school.getId(), currentUserId)) {
            return school;
        }
        
        // 创建副本进行脱敏
        IndonesiaSchool maskedSchool = new IndonesiaSchool();
        maskedSchool.setId(school.getId());
        maskedSchool.setName(school.getName());
        maskedSchool.setEnglishName(school.getEnglishName());
        maskedSchool.setDescription(school.getDescription());
        maskedSchool.setLogoUrl(school.getLogoUrl());
        maskedSchool.setPhotos(school.getPhotos()); // 添加photos字段复制
        maskedSchool.setWebsite(school.getWebsite());
        maskedSchool.setSchoolNature(school.getSchoolNature());
        maskedSchool.setCooperationNeeds(school.getCooperationNeeds());
        maskedSchool.setCooperationNeedsDetail(school.getCooperationNeedsDetail());
        maskedSchool.setLocation(school.getLocation());
        maskedSchool.setAddress(school.getAddress());
        maskedSchool.setAllianceStatus(school.getAllianceStatus());
        maskedSchool.setCreateTime(school.getCreateTime());
        maskedSchool.setUpdateTime(school.getUpdateTime());
        
        // 添加缺失的非敏感字段
        maskedSchool.setDepartmentIntroduction(school.getDepartmentIntroduction());
        maskedSchool.setMajorPrograms(school.getMajorPrograms());
        maskedSchool.setCooperationPrograms(school.getCooperationPrograms());
        
        // 脱敏敏感信息
        maskedSchool.setContactName(school.getMaskedContactName());
        maskedSchool.setContactPosition("***");
        maskedSchool.setContactPhone(school.getMaskedContactPhone());
        maskedSchool.setContactEmail(school.getMaskedContactEmail());
        maskedSchool.setContactAddress("***");
        
        return maskedSchool;
    }

    @Override
    public byte[] exportToExcel(Map<String, Object> queryParams, Boolean maskSensitive) {
        try {
            // 根据查询条件获取数据
            List<IndonesiaSchool> schools = getSchoolsForExport(queryParams);
            
            // 敏感信息脱敏
            Long currentUserId = (Long) queryParams.get("currentUserId");
            if (maskSensitive != null && maskSensitive) {
                schools = schools.stream()
                        .map(school -> maskSensitiveInfo(school, currentUserId))
                        .collect(Collectors.toList());
            }
            
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("印尼高校数据");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID", "高校名称", "英文名称", "简介", "Logo URL", "官网地址", 
                "学校性质", "合作需求", "合作需求详情", "地理位置", "详细地址",
                "院系介绍", "主要专业列表", "合作专业列表",
                "联系人姓名", "联系人职位", "联系人电话", "联系人邮箱", "联系人地址",
                "入盟状态", "创建时间", "更新时间"
            };
            
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            
            // 填充数据
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < schools.size(); i++) {
                IndonesiaSchool school = schools.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(school.getId() != null ? school.getId() : 0);
                row.createCell(1).setCellValue(school.getName() != null ? school.getName() : "");
                row.createCell(2).setCellValue(school.getEnglishName() != null ? school.getEnglishName() : "");
                row.createCell(3).setCellValue(school.getDescription() != null ? school.getDescription() : "");
                row.createCell(4).setCellValue(school.getLogoUrl() != null ? school.getLogoUrl() : "");
                row.createCell(5).setCellValue(school.getWebsite() != null ? school.getWebsite() : "");
                row.createCell(6).setCellValue(school.getSchoolNature() != null ? school.getSchoolNature() : "");
                row.createCell(7).setCellValue(school.getCooperationNeeds() != null ? school.getCooperationNeeds() : "");
                row.createCell(8).setCellValue(school.getCooperationNeedsDetail() != null ? school.getCooperationNeedsDetail() : "");
                row.createCell(9).setCellValue(school.getLocation() != null ? school.getLocation() : "");
                row.createCell(10).setCellValue(school.getAddress() != null ? school.getAddress() : "");
                
                // 新增字段：院系介绍
                row.createCell(11).setCellValue(school.getDepartmentIntroduction() != null ? school.getDepartmentIntroduction() : "");
                
                // 新增字段：主要专业（直接使用字符串）
                String majorProgramsStr = "";
                if (school.getMajorPrograms() != null && !school.getMajorPrograms().isEmpty()) {
                    majorProgramsStr = school.getMajorPrograms();
                }
                row.createCell(12).setCellValue(majorProgramsStr);
                
                // 新增字段：合作专业（直接使用字符串）
                String cooperationProgramsStr = "";
                if (school.getCooperationPrograms() != null && !school.getCooperationPrograms().isEmpty()) {
                    cooperationProgramsStr = school.getCooperationPrograms();
                }
                row.createCell(13).setCellValue(cooperationProgramsStr);
                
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
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            log.error("导出印尼高校数据到Excel失败", e);
            throw new RuntimeException("导出失败", e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importFromExcel(MultipartFile file, Long currentUserId) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        int errorCount = 0;
        
        try {
            Workbook workbook = WorkbookFactory.create(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            
            // 验证表头
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException("Excel文件格式错误：缺少表头");
            }
            
            // 获取现有高校名称，用于重复检查
            Set<String> existingNames = this.list().stream()
                .map(IndonesiaSchool::getName)
                .collect(Collectors.toSet());
            
            // 处理数据行
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    IndonesiaSchool school = parseRowToSchool(row, currentUserId);
                    
                    // 检查高校名称是否重复
                    if (existingNames.contains(school.getName())) {
                        errors.add(String.format("第%d行：高校名称'%s'已存在", i + 1, school.getName()));
                        errorCount++;
                        continue;
                    }
                    
                    // 保存高校
                    if (this.save(school)) {
                        existingNames.add(school.getName());
                        successCount++;
                    } else {
                        errors.add(String.format("第%d行：保存失败", i + 1));
                        errorCount++;
                    }
                    
                } catch (Exception e) {
                    errors.add(String.format("第%d行：%s", i + 1, e.getMessage()));
                    errorCount++;
                }
            }
            
            workbook.close();
            
        } catch (Exception e) {
            log.error("导入印尼高校数据失败", e);
            throw new RuntimeException("导入失败：" + e.getMessage());
        }
        
        result.put("successCount", successCount);
        result.put("errorCount", errorCount);
        result.put("errors", errors);
        result.put("message", String.format("导入完成：成功%d条，失败%d条", successCount, errorCount));
        
        return result;
    }

    @Override
    public byte[] generateImportTemplate() {
        try {
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("印尼高校导入模板");
            
            // 创建表头
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "高校名称*", "英文名称", "简介", "Logo URL", "官网地址", 
                "学校性质*", "合作需求*", "合作需求详情", "地理位置*", "详细地址",
                "院系介绍", "主要专业列表", "合作专业列表",
                "联系人姓名*", "联系人职位", "联系人电话*", "联系人邮箱*", "联系人地址",
                "入盟状态"
            };
            
            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }
            
            // 添加示例数据
            Row exampleRow = sheet.createRow(1);
            exampleRow.createCell(0).setCellValue("雅加达国立大学");
            exampleRow.createCell(1).setCellValue("Jakarta State University");
            exampleRow.createCell(2).setCellValue("印尼知名公立大学");
            exampleRow.createCell(3).setCellValue("https://example.com/logo.png");
            exampleRow.createCell(4).setCellValue("https://www.unj.ac.id");
            exampleRow.createCell(5).setCellValue("national_undergraduate");
            exampleRow.createCell(6).setCellValue("talent_training");
            exampleRow.createCell(7).setCellValue("希望与中国高校开展人才联合培养项目");
            exampleRow.createCell(8).setCellValue("java");
            exampleRow.createCell(9).setCellValue("雅加达市中心");
            exampleRow.createCell(10).setCellValue("学校设有工程学院、商学院、文学院等多个院系");
            exampleRow.createCell(11).setCellValue("计算机科学,电子工程,国际商务,英语文学");
            exampleRow.createCell(12).setCellValue("软件工程,机械工程,市场营销");
            exampleRow.createCell(13).setCellValue("张三");
            exampleRow.createCell(14).setCellValue("国际合作部主任");
            exampleRow.createCell(15).setCellValue("+62-21-1234567");
            exampleRow.createCell(16).setCellValue("zhangsan@unj.ac.id");
            exampleRow.createCell(17).setCellValue("雅加达市国际合作部");
            exampleRow.createCell(18).setCellValue("pending");
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            log.error("生成印尼高校导入模板失败", e);
            throw new RuntimeException("生成模板失败", e);
        }
    }

    /**
     * 根据查询条件获取高校数据用于导出
     */
    private List<IndonesiaSchool> getSchoolsForExport(Map<String, Object> queryParams) {
        String name = (String) queryParams.get("name");
        String schoolNature = (String) queryParams.get("schoolNature");
        String location = (String) queryParams.get("location");
        String allianceStatus = (String) queryParams.get("allianceStatus");
        Boolean ownerOnly = (Boolean) queryParams.get("ownerOnly");
        Long currentUserId = (Long) queryParams.get("currentUserId");
        Boolean maskSensitive = (Boolean) queryParams.get("maskSensitive");
        
        LambdaQueryWrapper<IndonesiaSchool> wrapper = new LambdaQueryWrapper<>();
        
        // 基本条件查询
        wrapper.like(StringUtils.hasText(name), IndonesiaSchool::getName, name)
               .eq(StringUtils.hasText(schoolNature), IndonesiaSchool::getSchoolNature, schoolNature)
               .eq(StringUtils.hasText(location), IndonesiaSchool::getLocation, location)
               .eq(StringUtils.hasText(allianceStatus), IndonesiaSchool::getAllianceStatus, allianceStatus);
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            wrapper.and(w -> w.eq(IndonesiaSchool::getOwnerUserId, currentUserId)
                             .or()
                             .eq(IndonesiaSchool::getCreateBy, currentUserId));
        }
        
        wrapper.orderByDesc(IndonesiaSchool::getCreateTime);
        
        List<IndonesiaSchool> schools = this.list(wrapper);
        
        // 敏感信息脱敏
        if (maskSensitive != null && maskSensitive) {
            schools = schools.stream()
                .map(school -> maskSensitiveInfo(school, currentUserId))
                .collect(Collectors.toList());
        }
        
        return schools;
    }

    /**
     * 解析Excel行数据为印尼高校对象
     */
    private IndonesiaSchool parseRowToSchool(Row row, Long currentUserId) {
        IndonesiaSchool school = new IndonesiaSchool();
        
        // 必填字段验证
        String name = getCellStringValue(row.getCell(0));
        if (!StringUtils.hasText(name)) {
            throw new IllegalArgumentException("高校名称不能为空");
        }
        school.setName(name.trim());
        
        // 可选字段
        school.setEnglishName(getCellStringValue(row.getCell(1)));
        school.setDescription(getCellStringValue(row.getCell(2)));
        school.setLogoUrl(getCellStringValue(row.getCell(3)));
        school.setWebsite(getCellStringValue(row.getCell(4)));
        
        // 学校性质（必填）
        String schoolNature = getCellStringValue(row.getCell(5));
        if (!StringUtils.hasText(schoolNature)) {
            throw new IllegalArgumentException("学校性质不能为空");
        }
        school.setSchoolNature(schoolNature.trim());
        
        // 合作需求（必填）
        String cooperationNeeds = getCellStringValue(row.getCell(6));
        if (!StringUtils.hasText(cooperationNeeds)) {
            throw new IllegalArgumentException("合作需求不能为空");
        }
        school.setCooperationNeeds(cooperationNeeds.trim());
        
        school.setCooperationNeedsDetail(getCellStringValue(row.getCell(7)));
        
        // 地理位置（必填）
        String location = getCellStringValue(row.getCell(8));
        if (!StringUtils.hasText(location)) {
            throw new IllegalArgumentException("地理位置不能为空");
        }
        school.setLocation(location.trim());
        
        school.setAddress(getCellStringValue(row.getCell(9)));
        
        // 新增字段：院系介绍
        school.setDepartmentIntroduction(getCellStringValue(row.getCell(10)));
        
        // 新增字段：主要专业（直接设置字符串）
        String majorProgramsStr = getCellStringValue(row.getCell(11));
        school.setMajorPrograms(majorProgramsStr);
        
        // 新增字段：合作专业（直接设置字符串）
        String cooperationProgramsStr = getCellStringValue(row.getCell(12));
        school.setCooperationPrograms(cooperationProgramsStr);
        
        // 联系人信息（必填）
        String contactName = getCellStringValue(row.getCell(13));
        if (!StringUtils.hasText(contactName)) {
            throw new IllegalArgumentException("联系人姓名不能为空");
        }
        school.setContactName(contactName.trim());
        
        school.setContactPosition(getCellStringValue(row.getCell(14)));
        
        String contactPhone = getCellStringValue(row.getCell(15));
        if (!StringUtils.hasText(contactPhone)) {
            throw new IllegalArgumentException("联系人电话不能为空");
        }
        school.setContactPhone(contactPhone.trim());
        
        String contactEmail = getCellStringValue(row.getCell(16));
        if (!StringUtils.hasText(contactEmail)) {
            throw new IllegalArgumentException("联系人邮箱不能为空");
        }
        school.setContactEmail(contactEmail.trim());
        
        school.setContactAddress(getCellStringValue(row.getCell(17)));
        
        // 入盟状态（可选）
        String allianceStatus = getCellStringValue(row.getCell(18));
        if (StringUtils.hasText(allianceStatus)) {
            school.setAllianceStatus(allianceStatus.trim());
        } else {
            school.setNotJoined(); // 默认未入盟
        }
        
        // 设置默认值
        school.setCreateBy(currentUserId);
        school.setCreateTime(LocalDateTime.now());
        school.setOwnerUserId(currentUserId);
        
        return school;
    }

    /**
     * 获取单元格字符串值
     */
    private String getCellStringValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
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
                return "";
        }
    }
}
package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.Company;
import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.mapper.CompanyMapper;
import com.indochina.platform.service.CompanyService;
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
 * 企业业务逻辑实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyServiceImpl extends BaseServiceImpl<CompanyMapper, Company> implements CompanyService {

    private final UserService userService;

    @Override
    public IPage<Company> getCompanyPage(Page<Company> page, String name, String companyNature, 
                                         String industryType, String city, String allianceStatus,
                                         Boolean ownerOnly, Long currentUserId, Boolean maskSensitive) {
        
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        
        // 基本条件查询
        wrapper.like(StringUtils.hasText(name), Company::getName, name)
               .eq(StringUtils.hasText(companyNature), Company::getCompanyNature, companyNature)
               .eq(StringUtils.hasText(industryType), Company::getIndustryType, industryType)
               .eq(StringUtils.hasText(city), Company::getCity, city)
               .eq(StringUtils.hasText(allianceStatus), Company::getAllianceStatus, allianceStatus);
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            // 只查询自己拥有的数据 - 严格匹配ownerUserId，不允许null值
            wrapper.eq(Company::getOwnerUserId, currentUserId);
        }
        
        // 排序
        wrapper.orderByDesc(Company::getCreateTime);
        
        IPage<Company> result = this.page(page, wrapper);
        
        // 敏感信息脱敏处理
        if (maskSensitive != null && maskSensitive) {
            List<Company> maskedRecords = result.getRecords().stream()
                    .map(company -> maskSensitiveInfo(company, currentUserId))
                    .collect(Collectors.toList());
            result.setRecords(maskedRecords);
        }
        
        return result;
    }

    @Override
    public Company getCompanyById(Long id, Long currentUserId, Boolean maskSensitive) {
        Company company = this.getById(id);
        if (company == null) {
            return null;
        }
        
        // 敏感信息脱敏
        if (maskSensitive != null && maskSensitive) {
            company = maskSensitiveInfo(company, currentUserId);
        }
        
        return company;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createCompany(Company company, Long currentUserId) {
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        // 设置创建信息
        company.setCreateBy(currentUserId);
        company.setCreateTime(LocalDateTime.now());
        
        // 根据用户类型设置所属用户
        if (UserType.CHINA_COMPANY.equals(currentUser.getUserType()) || 
            UserType.ADMIN.equals(currentUser.getUserType()) || 
            UserType.SUPER_ADMIN.equals(currentUser.getUserType())) {
            
            // 企业用户创建的数据归属于自己，管理员创建的数据可以指定归属
            if (company.getOwnerUserId() == null) {
                if (UserType.CHINA_COMPANY.equals(currentUser.getUserType())) {
                    company.setOwnerUserId(currentUserId);
                }
            }
        } else {
            throw new AccessDeniedException("您没有权限创建企业信息");
        }
        
        // 默认设置为未入盟
        if (company.getAllianceStatus() == null) {
            company.setAllianceStatus("not_joined");
        }
        
        return this.save(company);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createCompanyForFrontend(Company company, Long currentUserId) {
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        // 验证用户类型，只允许中资企业用户使用此接口
        if (!UserType.CHINA_COMPANY.equals(currentUser.getUserType())) {
            throw new AccessDeniedException("只有中资企业用户可以使用此接口创建企业信息");
        }
        
        // 设置创建信息
        company.setCreateBy(currentUserId);
        company.setCreateTime(LocalDateTime.now());
        
        // 强制设置所属用户为当前用户（前台用户创建的企业必须归属于自己）
        company.setOwnerUserId(currentUserId);
        log.info("前台创建企业 - 设置ownerUserId: {}", currentUserId);
        
        // 默认设置为未入盟
        if (company.getAllianceStatus() == null) {
            company.setAllianceStatus("not_joined");
        }
        
        return this.save(company);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCompany(Company company, Long currentUserId) {
        // 检查数据权限
        if (!hasPermission(company.getId(), currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此企业信息");
        }
        
        // 设置更新信息
        company.setUpdateBy(currentUserId);
        company.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(company);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCompany(Long id, Long currentUserId) {
        // 检查数据权限
        if (!hasPermission(id, currentUserId)) {
            throw new AccessDeniedException("您没有权限删除此企业信息");
        }
        
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteCompanies(List<Long> ids, Long currentUserId) {
        // 检查所有数据的权限
        for (Long id : ids) {
            if (!hasPermission(id, currentUserId)) {
                throw new AccessDeniedException("您没有权限删除部分企业信息");
            }
        }
        
        return this.removeByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean transferOwnership(Long companyId, Long newOwnerId, Long currentUserId) {
        // 检查权限
        if (!hasPermission(companyId, currentUserId)) {
            throw new AccessDeniedException("您没有权限转移此企业的所有权");
        }
        
        // 检查新拥有者是否存在且为企业用户
        User newOwner = userService.getById(newOwnerId);
        if (newOwner == null || !UserType.CHINA_COMPANY.equals(newOwner.getUserType())) {
            throw new IllegalArgumentException("新拥有者必须是企业用户");
        }
        
        LambdaUpdateWrapper<Company> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Company::getId, companyId)
               .set(Company::getOwnerUserId, newOwnerId)
               .set(Company::getUpdateBy, currentUserId)
               .set(Company::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAllianceStatus(Long companyId, String allianceStatus, Long currentUserId) {
        // 检查权限
        if (!hasPermission(companyId, currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此企业的入盟状态");
        }
        
        LambdaUpdateWrapper<Company> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Company::getId, companyId)
               .set(Company::getAllianceStatus, allianceStatus)
               .set(Company::getUpdateBy, currentUserId)
               .set(Company::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateAllianceStatus(List<Long> ids, String allianceStatus, Long currentUserId) {
        // 检查所有数据的权限
        for (Long id : ids) {
            if (!hasPermission(id, currentUserId)) {
                throw new AccessDeniedException("您没有权限修改部分企业的入盟状态");
            }
        }
        
        LambdaUpdateWrapper<Company> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(Company::getId, ids)
               .set(Company::getAllianceStatus, allianceStatus)
               .set(Company::getUpdateBy, currentUserId)
               .set(Company::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    public Object getStatistics(Long currentUserId, Boolean ownerOnly) {
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            wrapper.and(w -> w.eq(Company::getOwnerUserId, currentUserId)
                             .or()
                             .eq(Company::getCreateBy, currentUserId));
        }
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 总数统计
        Long totalCount = this.count(wrapper);
        statistics.put("totalCount", totalCount);
        
        // 按企业性质统计
        Map<String, Long> natureStats = new HashMap<>();
        for (Company.CompanyNature nature : Company.CompanyNature.values()) {
            LambdaQueryWrapper<Company> natureWrapper = wrapper.clone();
            natureWrapper.eq(Company::getCompanyNature, nature.getCode());
            Long count = this.count(natureWrapper);
            natureStats.put(nature.getDescription(), count);
        }
        statistics.put("natureStats", natureStats);
        
        // 按行业类型统计
        Map<String, Long> industryStats = new HashMap<>();
        for (Company.IndustryType industry : Company.IndustryType.values()) {
            LambdaQueryWrapper<Company> industryWrapper = wrapper.clone();
            industryWrapper.eq(Company::getIndustryType, industry.getCode());
            Long count = this.count(industryWrapper);
            industryStats.put(industry.getDescription(), count);
        }
        statistics.put("industryStats", industryStats);
        
        // 按入盟状态统计
        Map<String, Long> allianceStats = new HashMap<>();
        for (Company.AllianceStatus status : Company.AllianceStatus.values()) {
            LambdaQueryWrapper<Company> statusWrapper = wrapper.clone();
            statusWrapper.eq(Company::getAllianceStatus, status.getCode());
            Long count = this.count(statusWrapper);
            allianceStats.put(status.getDescription(), count);
        }
        statistics.put("allianceStats", allianceStats);
        
        return statistics;
    }

    @Override
    public List<Company> getCompaniesByOwnerId(Long ownerId, Boolean maskSensitive) {
        log.info("查询用户拥有的企业 - ownerId: {}, maskSensitive: {}", ownerId, maskSensitive);
        
        if (ownerId == null) {
            log.warn("ownerId为null，返回空列表");
            return new ArrayList<>();
        }
        
        LambdaQueryWrapper<Company> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Company::getOwnerUserId, ownerId)
               .orderByDesc(Company::getCreateTime);
        
        List<Company> companies = this.list(wrapper);
        log.info("数据库查询结果 - 找到 {} 个企业", companies != null ? companies.size() : 0);
        
        if (companies != null && !companies.isEmpty()) {
            for (Company company : companies) {
                log.info("企业信息 - ID: {}, 名称: {}, ownerUserId: {}", 
                    company.getId(), company.getName(), company.getOwnerUserId());
            }
        }
        
        // 敏感信息脱敏处理
        if (maskSensitive != null && maskSensitive) {
            companies = companies.stream()
                    .map(company -> maskSensitiveInfo(company, ownerId))
                    .collect(Collectors.toList());
        }
        
        return companies;
    }

    @Override
    public boolean hasPermission(Long companyId, Long currentUserId) {
        if (currentUserId == null) {
            return false;
        }
        
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            return false;
        }
        
        // 超级管理员和管理员有所有权限（包括编辑权限）
        if (UserType.SUPER_ADMIN.equals(currentUser.getUserType()) || 
            UserType.ADMIN.equals(currentUser.getUserType())) {
            return true;
        }
        
        // 获取企业信息
        Company company = this.getById(companyId);
        if (company == null) {
            return false;
        }
        
        // 检查是否为数据拥有者或创建者
        return Objects.equals(company.getOwnerUserId(), currentUserId) || 
               Objects.equals(company.getCreateBy(), currentUserId);
    }

    /**
     * 检查是否有查看敏感信息的权限
     * 根据权限系统设计文档，只有后台管理员才能查看完整敏感信息
     * 所有前台用户（包括印尼高校、中资企业等）都只能看到脱敏信息
     */
    private boolean hasViewSensitivePermission(Long currentUserId) {
        if (currentUserId == null) {
            return false;
        }
        
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            return false;
        }
        
        // 只有后台管理员才能查看敏感信息
        return UserType.SUPER_ADMIN.equals(currentUser.getUserType()) || 
               UserType.ADMIN.equals(currentUser.getUserType());
    }

    @Override
    public Company maskSensitiveInfo(Company company, Long currentUserId) {
        if (company == null) {
            return null;
        }
        
        // 检查是否有查看敏感信息的权限（仅限后台管理员）
        if (hasViewSensitivePermission(currentUserId)) {
            return company;
        }
        
        // 创建副本进行脱敏
        Company maskedCompany = new Company();
        // 复制非敏感信息
        maskedCompany.setId(company.getId());
        maskedCompany.setName(company.getName());
        maskedCompany.setEnglishName(company.getEnglishName());
        maskedCompany.setDescription(company.getDescription());
        maskedCompany.setLogoUrl(company.getLogoUrl());
        maskedCompany.setWebsite(company.getWebsite());
        maskedCompany.setCompanyNature(company.getCompanyNature());
        maskedCompany.setIndustryType(company.getIndustryType());
        maskedCompany.setCity(company.getCity());
        maskedCompany.setAddress(company.getAddress());
        maskedCompany.setBusinessScope(company.getBusinessScope());
        maskedCompany.setAllianceStatus(company.getAllianceStatus());
        maskedCompany.setCreateTime(company.getCreateTime());
        maskedCompany.setUpdateTime(company.getUpdateTime());
        
        // 复制招聘信息（非敏感信息）
        maskedCompany.setJobTitles(company.getJobTitles());
        maskedCompany.setJobSalaries(company.getJobSalaries());
        maskedCompany.setJobDescriptions(company.getJobDescriptions());
        maskedCompany.setJobRequirements(company.getJobRequirements());
        maskedCompany.setJobBenefits(company.getJobBenefits());
        maskedCompany.setHiringNum(company.getHiringNum());
        
        // 复制需求信息（非敏感信息）
        maskedCompany.setTrainingNeeds(company.getTrainingNeeds());
        maskedCompany.setOtherNeeds(company.getOtherNeeds());
        
        // 脱敏敏感信息
        maskedCompany.setContactName("***");
        maskedCompany.setContactPhone("***");
        maskedCompany.setContactEmail("***");
        maskedCompany.setContactPosition("***");
        maskedCompany.setContactAddress("***");
        
        return maskedCompany;
    }

    @Override
    public byte[] exportToExcel(Map<String, Object> queryParams) {
        try {
            // 获取所有企业数据
            List<Company> companies = this.list();
            
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("企业信息");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID", "企业名称", "英文名称", "企业简介", "官网地址", 
                "企业性质", "行业类型", "所在城市", "详细地址", "经营范围",
                "联系人", "联系电话", "联系邮箱", "入盟状态", "创建时间"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 填充数据行
            for (int i = 0; i < companies.size(); i++) {
                Company company = companies.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(company.getId() != null ? company.getId() : 0);
                row.createCell(1).setCellValue(company.getName() != null ? company.getName() : "");
                row.createCell(2).setCellValue(company.getEnglishName() != null ? company.getEnglishName() : "");
                row.createCell(3).setCellValue(company.getDescription() != null ? company.getDescription() : "");
                row.createCell(4).setCellValue(company.getWebsite() != null ? company.getWebsite() : "");
                row.createCell(5).setCellValue(company.getCompanyNature() != null ? company.getCompanyNature() : "");
                row.createCell(6).setCellValue(company.getIndustryType() != null ? company.getIndustryType() : "");
                row.createCell(7).setCellValue(company.getCity() != null ? company.getCity() : "");
                row.createCell(8).setCellValue(company.getAddress() != null ? company.getAddress() : "");
                row.createCell(9).setCellValue(company.getBusinessScope() != null ? company.getBusinessScope() : "");
                row.createCell(10).setCellValue(company.getContactName() != null ? company.getContactName() : "");
                row.createCell(11).setCellValue(company.getContactPhone() != null ? company.getContactPhone() : "");
                row.createCell(12).setCellValue(company.getContactEmail() != null ? company.getContactEmail() : "");
                row.createCell(13).setCellValue(company.getAllianceStatus() != null ? company.getAllianceStatus() : "");
                row.createCell(14).setCellValue(company.getCreateTime() != null ? company.getCreateTime().toString() : "");
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 将工作簿写入字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("导出企业Excel失败", e);
            throw new RuntimeException("导出Excel失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> importFromExcel(MultipartFile file, Long currentUserId) {
        // Excel导入功能待实现
        throw new UnsupportedOperationException("Excel导入功能待实现");
    }

    @Override
    public byte[] generateImportTemplate() {
        try {
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("企业导入模板");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "企业名称*", "英文名称", "企业简介", "官网地址", 
                "企业性质*", "行业类型*", "所在城市*", "详细地址", "经营范围",
                "联系人*", "联系电话*", "联系邮箱", "入盟状态"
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
            
            // 添加示例数据行
            Row exampleRow = sheet.createRow(1);
            exampleRow.createCell(0).setCellValue("示例企业有限公司");
            exampleRow.createCell(1).setCellValue("Example Company Ltd");
            exampleRow.createCell(2).setCellValue("这是一个示例企业的简介");
            exampleRow.createCell(3).setCellValue("https://www.example.com");
            exampleRow.createCell(4).setCellValue("PRIVATE");
            exampleRow.createCell(5).setCellValue("TECHNOLOGY");
            exampleRow.createCell(6).setCellValue("雅加达");
            exampleRow.createCell(7).setCellValue("雅加达市中心商业区");
            exampleRow.createCell(8).setCellValue("软件开发、技术咨询");
            exampleRow.createCell(9).setCellValue("张三");
            exampleRow.createCell(10).setCellValue("+62-21-12345678");
            exampleRow.createCell(11).setCellValue("contact@example.com");
            exampleRow.createCell(12).setCellValue("not_joined");
            
            // 添加说明行
            Row noteRow = sheet.createRow(3);
            noteRow.createCell(0).setCellValue("说明：带*号的字段为必填项");
            
            Row noteRow2 = sheet.createRow(4);
            noteRow2.createCell(0).setCellValue("企业性质可选值：CENTRAL_SOE(央企), STATE_OWNED(国企), PRIVATE_LISTED(民营上市), PRIVATE(民营), FOREIGN(外资), JOINT_VENTURE(合资), OTHER(其他)");
            
            Row noteRow3 = sheet.createRow(5);
            noteRow3.createCell(0).setCellValue("行业类型可选值：TECHNOLOGY(科技), MANUFACTURING(制造), FINANCE(金融), EDUCATION(教育), HEALTHCARE(医疗), CONSTRUCTION(建筑), ENERGY(能源), TRANSPORTATION(交通), AGRICULTURE(农业), OTHER(其他)");
            
            Row noteRow4 = sheet.createRow(6);
            noteRow4.createCell(0).setCellValue("入盟状态可选值：not_joined(未入盟), pending(申请中), joined(已入盟)");
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            log.error("生成企业导入模板失败", e);
            throw new RuntimeException("生成模板失败: " + e.getMessage());
        }
    }
}
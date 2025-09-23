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
import java.time.LocalDateTime;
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
                "ID", "企业名称", "英文名称", "企业简介", "Logo URL", "官网地址", 
                "企业性质", "行业类型", "所在城市", "详细地址", "经营范围",
                "联系人", "联系人职位", "联系电话", "联系邮箱", "联系地址",
                "职位名称", "薪资范围", "职位描述", "任职要求", "福利待遇", "招聘人数",
                "培训需求", "其他需求", "入盟状态", "所属用户ID", 
                "创建时间", "更新时间", "创建人", "更新人"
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
                row.createCell(4).setCellValue(company.getLogoUrl() != null ? company.getLogoUrl() : "");
                row.createCell(5).setCellValue(company.getWebsite() != null ? company.getWebsite() : "");
                row.createCell(6).setCellValue(company.getCompanyNature() != null ? company.getCompanyNature() : "");
                row.createCell(7).setCellValue(company.getIndustryType() != null ? company.getIndustryType() : "");
                row.createCell(8).setCellValue(company.getCity() != null ? company.getCity() : "");
                row.createCell(9).setCellValue(company.getAddress() != null ? company.getAddress() : "");
                row.createCell(10).setCellValue(company.getBusinessScope() != null ? company.getBusinessScope() : "");
                row.createCell(11).setCellValue(company.getContactName() != null ? company.getContactName() : "");
                row.createCell(12).setCellValue(company.getContactPosition() != null ? company.getContactPosition() : "");
                row.createCell(13).setCellValue(company.getContactPhone() != null ? company.getContactPhone() : "");
                row.createCell(14).setCellValue(company.getContactEmail() != null ? company.getContactEmail() : "");
                row.createCell(15).setCellValue(company.getContactAddress() != null ? company.getContactAddress() : "");
                row.createCell(16).setCellValue(company.getJobTitles() != null ? company.getJobTitles() : "");
                row.createCell(17).setCellValue(company.getJobSalaries() != null ? company.getJobSalaries() : "");
                row.createCell(18).setCellValue(company.getJobDescriptions() != null ? company.getJobDescriptions() : "");
                row.createCell(19).setCellValue(company.getJobRequirements() != null ? company.getJobRequirements() : "");
                row.createCell(20).setCellValue(company.getJobBenefits() != null ? company.getJobBenefits() : "");
                row.createCell(21).setCellValue(company.getHiringNum() != null ? company.getHiringNum() : 0);
                row.createCell(22).setCellValue(company.getTrainingNeeds() != null ? company.getTrainingNeeds() : "");
                row.createCell(23).setCellValue(company.getOtherNeeds() != null ? company.getOtherNeeds() : "");
                row.createCell(24).setCellValue(company.getAllianceStatus() != null ? company.getAllianceStatus() : "");
                row.createCell(25).setCellValue(company.getOwnerUserId() != null ? company.getOwnerUserId() : 0);
                row.createCell(26).setCellValue(company.getCreateTime() != null ? company.getCreateTime().toString() : "");
                row.createCell(27).setCellValue(company.getUpdateTime() != null ? company.getUpdateTime().toString() : "");
                row.createCell(28).setCellValue(company.getCreateBy() != null ? company.getCreateBy() : 0);
                row.createCell(29).setCellValue(company.getUpdateBy() != null ? company.getUpdateBy() : 0);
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

    /**
     * 从Excel文件导入企业数据
     * @param file Excel文件
     * @param currentUserId 当前用户ID
     * @return 导入结果统计信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> importFromExcel(MultipartFile file, Long currentUserId) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        int successCount = 0;
        int errorCount = 0;
        
        try {
            // 验证文件
            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("文件不能为空");
            }
            
            if (!file.getOriginalFilename().toLowerCase().endsWith(".xlsx") && 
                !file.getOriginalFilename().toLowerCase().endsWith(".xls")) {
                throw new IllegalArgumentException("文件格式不正确，请上传Excel文件");
            }
            
            // 读取Excel文件
            Workbook workbook = WorkbookFactory.create(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
            
            // 验证表头
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IllegalArgumentException("Excel文件格式错误：缺少表头");
            }
            
            // 预期的表头顺序（与模板一致）
            String[] expectedHeaders = {
                "ID", "企业名称", "英文名称", "企业简介", "Logo URL", "官网地址", 
                "企业性质", "行业类型", "所在城市", "详细地址", "经营范围",
                "联系人", "联系人职位", "联系电话", "联系邮箱", "联系地址",
                "职位名称", "薪资范围", "职位描述", "任职要求", "福利待遇", "招聘人数",
                "培训需求", "其他需求", "入盟状态", "所属用户ID", 
                "创建时间", "更新时间", "创建人", "更新人"
            };
            
            // 验证表头
            for (int i = 0; i < expectedHeaders.length; i++) {
                Cell cell = headerRow.getCell(i);
                String headerValue = cell != null ? cell.getStringCellValue().trim() : "";
                if (!expectedHeaders[i].equals(headerValue) && !headerValue.startsWith(expectedHeaders[i].replace("*", ""))) {
                    warnings.add("第" + (i + 1) + "列表头不匹配，期望：" + expectedHeaders[i] + "，实际：" + headerValue);
                }
            }
            
            // 处理数据行
            for (int rowIndex = 1; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null || isEmptyRow(row)) {
                    continue; // 跳过空行
                }
                
                try {
                    Company company = parseRowToCompany(row, currentUserId, rowIndex + 1);
                    if (company != null) {
                        // 验证必填字段
                        List<String> validationErrors = validateCompany(company, rowIndex + 1);
                        if (!validationErrors.isEmpty()) {
                            errors.addAll(validationErrors);
                            errorCount++;
                            continue;
                        }
                        
                        // 保存企业
                        this.save(company);
                        successCount++;
                    }
                } catch (Exception e) {
                    errors.add("第" + (rowIndex + 1) + "行数据处理失败：" + e.getMessage());
                    errorCount++;
                }
            }
            
            workbook.close();
            
        } catch (Exception e) {
            log.error("导入Excel失败", e);
            errors.add("文件处理失败：" + e.getMessage());
        }
        
        // 构建返回结果
        result.put("success", errors.isEmpty());
        result.put("successCount", successCount);
        result.put("errorCount", errorCount);
        result.put("totalCount", successCount + errorCount);
        result.put("errors", errors);
        result.put("warnings", warnings);
        
        // 根据导入结果设置消息
        if (errors.isEmpty()) {
            result.put("message", "导入成功");
        } else {
            result.put("message", String.format("导入完成：成功 %d 条，失败 %d 条", successCount, errorCount));
        }
        
        return result;
    }
    
    /**
     * 检查行是否为空
     * @param row Excel行
     * @return 是否为空行
     */
    private boolean isEmptyRow(Row row) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                String value = getCellStringValue(cell);
                if (StringUtils.hasText(value)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    /**
     * 将Excel行数据转换为Company对象
     * @param row Excel行
     * @param currentUserId 当前用户ID
     * @param rowNumber 行号（用于错误提示）
     * @return Company对象
     */
    private Company parseRowToCompany(Row row, Long currentUserId, int rowNumber) {
        Company company = new Company();
        
        try {
            // 基础信息
            company.setName(getCellStringValue(row.getCell(1))); // 企业名称
            company.setEnglishName(getCellStringValue(row.getCell(2))); // 英文名称
            company.setDescription(getCellStringValue(row.getCell(3))); // 企业简介
            company.setLogoUrl(getCellStringValue(row.getCell(4))); // Logo URL
            company.setWebsite(getCellStringValue(row.getCell(5))); // 官网地址
            company.setCompanyNature(getCellStringValue(row.getCell(6))); // 企业性质
            company.setIndustryType(getCellStringValue(row.getCell(7))); // 行业类型
            company.setCity(getCellStringValue(row.getCell(8))); // 所在城市
            company.setAddress(getCellStringValue(row.getCell(9))); // 详细地址
            company.setBusinessScope(getCellStringValue(row.getCell(10))); // 经营范围
            
            // 联系信息
            company.setContactName(getCellStringValue(row.getCell(11))); // 联系人
            company.setContactPosition(getCellStringValue(row.getCell(12))); // 联系人职位
            company.setContactPhone(getCellStringValue(row.getCell(13))); // 联系电话
            company.setContactEmail(getCellStringValue(row.getCell(14))); // 联系邮箱
            company.setContactAddress(getCellStringValue(row.getCell(15))); // 联系地址
            
            // 招聘信息
            company.setJobTitles(getCellStringValue(row.getCell(16))); // 职位名称
            company.setJobSalaries(getCellStringValue(row.getCell(17))); // 薪资范围
            company.setJobDescriptions(getCellStringValue(row.getCell(18))); // 职位描述
            company.setJobRequirements(getCellStringValue(row.getCell(19))); // 任职要求
            company.setJobBenefits(getCellStringValue(row.getCell(20))); // 福利待遇
            
            // 招聘人数处理
            String recruitmentCountStr = getCellStringValue(row.getCell(21));
            if (StringUtils.hasText(recruitmentCountStr)) {
                try {
                    company.setHiringNum(Integer.parseInt(recruitmentCountStr.trim()));
                } catch (NumberFormatException e) {
                    // 如果不是数字，设为null
                    company.setHiringNum(null);
                }
            }
            
            // 其他信息
            company.setTrainingNeeds(getCellStringValue(row.getCell(22))); // 培训需求
            company.setOtherNeeds(getCellStringValue(row.getCell(23))); // 其他需求
            company.setAllianceStatus(getCellStringValue(row.getCell(24))); // 入盟状态
            
            // 设置系统字段
            company.setOwnerUserId(currentUserId);
            company.setCreateTime(LocalDateTime.now());
            company.setUpdateTime(LocalDateTime.now());
            company.setCreateBy(currentUserId);
            company.setUpdateBy(currentUserId);
            
            return company;
            
        } catch (Exception e) {
            throw new RuntimeException("第" + rowNumber + "行数据解析失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取单元格字符串值
     * @param cell Excel单元格
     * @return 字符串值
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
                    // 处理数字，避免科学计数法
                    double numericValue = cell.getNumericCellValue();
                    if (numericValue == (long) numericValue) {
                        return String.valueOf((long) numericValue);
                    } else {
                        return String.valueOf(numericValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return null;
        }
    }
    
    /**
     * 验证Company对象的必填字段
     * @param company Company对象
     * @param rowNumber 行号
     * @return 验证错误列表
     */
    private List<String> validateCompany(Company company, int rowNumber) {
        List<String> errors = new ArrayList<>();
        
        // 验证必填字段
        if (!StringUtils.hasText(company.getName())) {
            errors.add("第" + rowNumber + "行：企业名称不能为空");
        }
        
        if (!StringUtils.hasText(company.getCompanyNature())) {
            errors.add("第" + rowNumber + "行：企业性质不能为空");
        } else {
            // 验证企业性质枚举值
            String[] validNatures = {"CENTRAL_SOE", "STATE_OWNED", "PRIVATE_LISTED", "PRIVATE", "FOREIGN", "JOINT_VENTURE", "OTHER"};
            boolean isValidNature = false;
            for (String validNature : validNatures) {
                if (validNature.equalsIgnoreCase(company.getCompanyNature())) {
                    company.setCompanyNature(validNature); // 统一大小写
                    isValidNature = true;
                    break;
                }
            }
            if (!isValidNature) {
                errors.add("第" + rowNumber + "行：企业性质值无效，请使用：" + String.join(", ", validNatures));
            }
        }
        
        if (!StringUtils.hasText(company.getIndustryType())) {
            errors.add("第" + rowNumber + "行：行业类型不能为空");
        } else {
            // 验证行业类型枚举值
            String[] validTypes = {"TECHNOLOGY", "MANUFACTURING", "FINANCE", "EDUCATION", "HEALTHCARE", "CONSTRUCTION", "ENERGY", "TRANSPORTATION", "AGRICULTURE", "OTHER"};
            boolean isValidType = false;
            for (String validType : validTypes) {
                if (validType.equalsIgnoreCase(company.getIndustryType())) {
                    company.setIndustryType(validType); // 统一大小写
                    isValidType = true;
                    break;
                }
            }
            if (!isValidType) {
                errors.add("第" + rowNumber + "行：行业类型值无效，请使用：" + String.join(", ", validTypes));
            }
        }
        
        if (!StringUtils.hasText(company.getCity())) {
            errors.add("第" + rowNumber + "行：所在城市不能为空");
        }
        
        if (!StringUtils.hasText(company.getContactName())) {
            errors.add("第" + rowNumber + "行：联系人不能为空");
        }
        
        if (!StringUtils.hasText(company.getContactPhone())) {
            errors.add("第" + rowNumber + "行：联系电话不能为空");
        }
        
        // 验证入盟状态
        if (StringUtils.hasText(company.getAllianceStatus())) {
            String[] validStatuses = {"not_joined", "pending", "joined"};
            boolean isValidStatus = false;
            for (String validStatus : validStatuses) {
                if (validStatus.equalsIgnoreCase(company.getAllianceStatus())) {
                    company.setAllianceStatus(validStatus); // 统一大小写
                    isValidStatus = true;
                    break;
                }
            }
            if (!isValidStatus) {
                errors.add("第" + rowNumber + "行：入盟状态值无效，请使用：" + String.join(", ", validStatuses));
            }
        } else {
            // 如果为空，设置默认值
            company.setAllianceStatus("not_joined");
        }
        
        // 验证邮箱格式
        if (StringUtils.hasText(company.getContactEmail())) {
            String emailRegex = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$";
            if (!company.getContactEmail().matches(emailRegex)) {
                errors.add("第" + rowNumber + "行：联系邮箱格式不正确");
            }
        }
        
        return errors;
    }

    @Override
    public byte[] generateImportTemplate() {
        try {
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("企业导入模板");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID", "企业名称*", "英文名称", "企业简介", "Logo URL", "官网地址", 
                "企业性质*", "行业类型*", "所在城市*", "详细地址", "经营范围",
                "联系人*", "联系人职位", "联系电话*", "联系邮箱", "联系地址",
                "职位名称", "薪资范围", "职位描述", "任职要求", "福利待遇", "招聘人数",
                "培训需求", "其他需求", "入盟状态", "所属用户ID", 
                "创建时间", "更新时间", "创建人", "更新人"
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
            exampleRow.createCell(0).setCellValue(""); // ID (导入时忽略)
            exampleRow.createCell(1).setCellValue("测试企业1");
            exampleRow.createCell(2).setCellValue("Test Company 1");
            exampleRow.createCell(3).setCellValue("测试企业1简介");
            exampleRow.createCell(4).setCellValue("");
            exampleRow.createCell(5).setCellValue("");
            exampleRow.createCell(6).setCellValue("PRIVATE");
            exampleRow.createCell(7).setCellValue("TECHNOLOGY");
            exampleRow.createCell(8).setCellValue("北京市");
            exampleRow.createCell(9).setCellValue("北京市朝阳区");
            exampleRow.createCell(10).setCellValue("软件开发");
            exampleRow.createCell(11).setCellValue("张三");
            exampleRow.createCell(12).setCellValue("总经理");
            exampleRow.createCell(13).setCellValue("13800138001");
            exampleRow.createCell(14).setCellValue("zhangsan@test.com");
            exampleRow.createCell(15).setCellValue("北京市朝阳区");
            exampleRow.createCell(16).setCellValue("软件工程师");
            exampleRow.createCell(17).setCellValue("8000-15000");
            exampleRow.createCell(18).setCellValue("负责软件开发");
            exampleRow.createCell(19).setCellValue("计算机专业");
            exampleRow.createCell(20).setCellValue("五险一金");
            exampleRow.createCell(21).setCellValue("5");
            exampleRow.createCell(22).setCellValue("技术培训");
            exampleRow.createCell(23).setCellValue("无");
            exampleRow.createCell(24).setCellValue("not_joined");
            exampleRow.createCell(25).setCellValue(""); // 所属用户ID (导入时忽略)
            exampleRow.createCell(26).setCellValue(""); // 创建时间 (导入时忽略)
            exampleRow.createCell(27).setCellValue(""); // 更新时间 (导入时忽略)
            exampleRow.createCell(28).setCellValue(""); // 创建人 (导入时忽略)
            exampleRow.createCell(29).setCellValue(""); // 更新人 (导入时忽略)
            
            // 添加说明行
            Row noteRow = sheet.createRow(3);
            noteRow.createCell(0).setCellValue("说明：带*号的字段为必填项，带(导入时忽略)的字段系统自动生成");
            
            Row noteRow2 = sheet.createRow(4);
            noteRow2.createCell(0).setCellValue("企业性质可选值：CENTRAL_SOE(央企), STATE_OWNED(国企), PRIVATE_LISTED(民营上市), PRIVATE(民营), FOREIGN(外资), JOINT_VENTURE(合资), OTHER(其他)");
            
            Row noteRow3 = sheet.createRow(5);
            noteRow3.createCell(0).setCellValue("行业类型可选值：TECHNOLOGY(科技), MANUFACTURING(制造), FINANCE(金融), EDUCATION(教育), HEALTHCARE(医疗), CONSTRUCTION(建筑), ENERGY(能源), TRANSPORTATION(交通), AGRICULTURE(农业), OTHER(其他)");
            
            Row noteRow4 = sheet.createRow(6);
            noteRow4.createCell(0).setCellValue("入盟状态可选值：not_joined(未入盟), pending(申请中), joined(已入盟)");
            
            Row noteRow5 = sheet.createRow(7);
            noteRow5.createCell(0).setCellValue("职位名称、薪资范围、职位描述、任职要求、福利待遇、招聘人数、培训需求、其他需求等字段可根据实际情况填写");
            
            Row noteRow6 = sheet.createRow(8);
            noteRow6.createCell(0).setCellValue("多个职位名称用逗号分隔，如：软件工程师,产品经理,UI设计师");
            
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
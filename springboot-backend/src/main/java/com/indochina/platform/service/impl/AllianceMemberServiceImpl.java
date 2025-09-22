package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.AllianceMember;
import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.mapper.AllianceMemberMapper;
import com.indochina.platform.service.AllianceMemberService;
import com.indochina.platform.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

/**
 * 联盟成员业务逻辑实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AllianceMemberServiceImpl extends BaseServiceImpl<AllianceMemberMapper, AllianceMember> implements AllianceMemberService {

    private final UserService userService;

    @Override
    public IPage<AllianceMember> getMemberPage(Page<AllianceMember> page, Long allianceId, String name, 
                                              String type, String status, Long currentUserId) {
        
        LambdaQueryWrapper<AllianceMember> wrapper = new LambdaQueryWrapper<>();
        
        // 基本条件查询
        wrapper.eq(allianceId != null, AllianceMember::getAllianceId, allianceId)
               .like(StringUtils.hasText(name), AllianceMember::getMemberName, name)
               .eq(StringUtils.hasText(type), AllianceMember::getMemberType, type)
               .eq(StringUtils.hasText(status), AllianceMember::getMemberStatus, status);
        
        // 排序
        wrapper.orderByDesc(AllianceMember::getJoinDate)
               .orderByDesc(AllianceMember::getCreateTime);
        
        IPage<AllianceMember> result = this.page(page, wrapper);
        
        return result;
    }

    @Override
    public AllianceMember getMemberById(Long id, Long currentUserId) {
        AllianceMember member = this.getById(id);
        if (member == null) {
            return null;
        }
        
        return member;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createMember(AllianceMember member, Long currentUserId) {
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        // 设置创建信息
        member.setCreateBy(currentUserId);
        member.setCreateTime(LocalDateTime.now());
        
        // 根据用户类型验证权限
        if (!UserType.CHINA_COMPANY.equals(currentUser.getUserType()) && 
            !UserType.INDONESIA_UNIVERSITY.equals(currentUser.getUserType()) &&
            !UserType.ADMIN.equals(currentUser.getUserType()) && 
            !UserType.SUPER_ADMIN.equals(currentUser.getUserType())) {
            throw new AccessDeniedException("您没有权限创建联盟成员信息");
        }
        
        // 默认设置为活跃状态
        if (member.getMemberStatus() == null) {
            member.setMemberStatus(AllianceMember.MemberStatus.active);
        }
        
        // 设置加入时间
        if (member.getJoinDate() == null) {
            member.setJoinDate(LocalDate.now());
        }
        
        return this.save(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMember(AllianceMember member, Long currentUserId) {
        // 检查数据权限
        if (!hasPermission(member.getId(), currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此联盟成员信息");
        }
        
        // 设置更新信息
        member.setUpdateBy(currentUserId);
        member.setUpdateTime(LocalDateTime.now());
        
        return this.updateById(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMember(Long id, Long currentUserId) {
        // 检查数据权限
        if (!hasPermission(id, currentUserId)) {
            throw new AccessDeniedException("您没有权限删除此联盟成员信息");
        }
        
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteMembers(List<Long> ids, Long currentUserId) {
        // 检查所有数据的权限
        for (Long id : ids) {
            if (!hasPermission(id, currentUserId)) {
                throw new AccessDeniedException("您没有权限删除部分联盟成员信息");
            }
        }
        
        return this.removeByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean transferOwnership(Long memberId, Long newOwnerId, Long currentUserId) {
        // 检查权限
        if (!hasPermission(memberId, currentUserId)) {
            throw new AccessDeniedException("您没有权限转移此联盟成员的所有权");
        }
        
        // 检查新拥有者是否存在
        User newOwner = userService.getById(newOwnerId);
        if (newOwner == null) {
            throw new IllegalArgumentException("新拥有者不存在");
        }
        
        // 由于ownerUserId字段不存在，此方法暂时不支持
        throw new UnsupportedOperationException("转移所有权功能暂不支持");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMemberStatus(Long memberId, String status, Long currentUserId) {
        // 检查权限
        if (!hasPermission(memberId, currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此联盟成员的状态");
        }
        
        LambdaUpdateWrapper<AllianceMember> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(AllianceMember::getId, memberId)
               .set(AllianceMember::getMemberStatus, status)
               .set(AllianceMember::getUpdateBy, currentUserId)
               .set(AllianceMember::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateMemberStatus(List<Long> ids, String status, Long currentUserId) {
        // 检查所有数据的权限
        for (Long id : ids) {
            if (!hasPermission(id, currentUserId)) {
                throw new AccessDeniedException("您没有权限修改部分联盟成员的状态");
            }
        }
        
        LambdaUpdateWrapper<AllianceMember> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(AllianceMember::getId, ids)
               .set(AllianceMember::getMemberStatus, status)
               .set(AllianceMember::getUpdateBy, currentUserId)
               .set(AllianceMember::getUpdateTime, LocalDateTime.now());
        
        return this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMemberRole(Long memberId, String memberRole, Long currentUserId) {
        // 检查权限
        if (!hasPermission(memberId, currentUserId)) {
            throw new AccessDeniedException("您没有权限修改此联盟成员的角色");
        }
        
        // 由于memberRole字段不存在，此方法暂时不支持
        throw new UnsupportedOperationException("更新成员角色功能暂不支持");
    }

    @Override
    public List<AllianceMember> getMembersByAllianceId(Long allianceId, Long currentUserId) {
        LambdaQueryWrapper<AllianceMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AllianceMember::getAllianceId, allianceId)
               .orderByDesc(AllianceMember::getJoinDate);
        
        List<AllianceMember> members = this.list(wrapper);
        
        return members;
    }

    @Override
    public Object getStatistics(Long allianceId, Long currentUserId, Boolean ownerOnly) {
        LambdaQueryWrapper<AllianceMember> wrapper = new LambdaQueryWrapper<>();
        
        // 联盟ID过滤
        if (allianceId != null) {
            wrapper.eq(AllianceMember::getAllianceId, allianceId);
        }
        
        // 数据权限控制 - 简化为只检查创建者
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            wrapper.eq(AllianceMember::getCreateBy, currentUserId);
        }
        
        Map<String, Object> statistics = new HashMap<>();
        
        // 总数统计
        Long totalCount = this.count(wrapper);
        statistics.put("totalCount", totalCount);
        
        // 按成员类型统计
        Map<String, Long> typeStats = new HashMap<>();
        for (AllianceMember.MemberType type : AllianceMember.MemberType.values()) {
            LambdaQueryWrapper<AllianceMember> typeWrapper = wrapper.clone();
            typeWrapper.eq(AllianceMember::getMemberType, type);
            Long count = this.count(typeWrapper);
            typeStats.put(type.getCode(), count);
        }
        statistics.put("typeStats", typeStats);
        
        // 按成员状态统计
        Map<String, Long> statusStats = new HashMap<>();
        for (AllianceMember.MemberStatus status : AllianceMember.MemberStatus.values()) {
            LambdaQueryWrapper<AllianceMember> statusWrapper = wrapper.clone();
            statusWrapper.eq(AllianceMember::getMemberStatus, status);
            Long count = this.count(statusWrapper);
            statusStats.put(status.getCode(), count);
        }
        statistics.put("statusStats", statusStats);
        
        return statistics;
    }

    @Override
    public boolean hasPermission(Long memberId, Long currentUserId) {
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
        
        // 获取成员信息
        AllianceMember member = this.getById(memberId);
        if (member == null) {
            return false;
        }
        
        // 检查是否为创建者
        return Objects.equals(member.getCreateBy(), currentUserId);
    }



    @Override
    public byte[] exportToExcel(Map<String, Object> queryParams) {
        try {
            // 获取所有成员数据
            List<AllianceMember> members = this.list();
            
            // 创建工作簿
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("联盟成员信息");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                "ID", "联盟ID", "成员名称", "成员类型", "加入时间", 
                "成员状态", "成员简介", "Logo URL", "网站", "创建时间"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 填充数据行
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < members.size(); i++) {
                AllianceMember member = members.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(member.getId() != null ? member.getId() : 0);
                row.createCell(1).setCellValue(member.getAllianceId() != null ? member.getAllianceId() : 0);
                row.createCell(2).setCellValue(member.getMemberName() != null ? member.getMemberName() : "");
                row.createCell(3).setCellValue(member.getMemberType() != null ? member.getMemberType().toString() : "");
                row.createCell(4).setCellValue(member.getJoinDate() != null ? member.getJoinDate().toString() : "");
                row.createCell(5).setCellValue(member.getMemberStatus() != null ? member.getMemberStatus().toString() : "");
                row.createCell(6).setCellValue(member.getDescription() != null ? member.getDescription() : "");
                row.createCell(7).setCellValue(member.getLogoUrl() != null ? member.getLogoUrl() : "");
                row.createCell(8).setCellValue(member.getWebsite() != null ? member.getWebsite() : "");
                row.createCell(9).setCellValue(member.getCreateTime() != null ? member.getCreateTime().format(formatter) : "");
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
                    AllianceMember member = new AllianceMember();
                    member.setAllianceId(Long.valueOf(getCellValue(row.getCell(1))));
                    member.setMemberName(getCellValue(row.getCell(2)));
                    String typeValue = getCellValue(row.getCell(3));
                    if (StringUtils.hasText(typeValue)) {
                        member.setMemberType(AllianceMember.MemberType.valueOf(typeValue.toUpperCase()));
                    }
                    member.setDescription(getCellValue(row.getCell(6)));
                    member.setLogoUrl(getCellValue(row.getCell(7)));
                    member.setWebsite(getCellValue(row.getCell(8)));
                    
                    if (createMember(member, currentUserId)) {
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
            
            // 创建样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 12);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            CellStyle exampleStyle = workbook.createCellStyle();
            exampleStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
            exampleStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            // 创建数据导入工作表
            Sheet dataSheet = workbook.createSheet("数据导入");
            
            // 创建标题行
            Row headerRow = dataSheet.createRow(0);
            String[] headers = {
                "ID(导入时忽略)", "联盟ID*", "成员名称*", "成员类型*", "加入时间(自动生成)", 
                "成员状态(默认active)", "成员简介", "Logo URL", "网站", "创建时间(自动生成)"
            };
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
                dataSheet.setColumnWidth(i, 4000);
            }
            
            // 添加示例数据行
            Row exampleRow = dataSheet.createRow(1);
            String[] exampleData = {
                "", // ID(导入时忽略)
                "1", // 联盟ID*
                "北京理工大学", // 成员名称*
                "china_university", // 成员类型*
                "", // 加入时间(自动生成)
                "active", // 成员状态
                "北京理工大学是中华人民共和国工业和信息化部直属的全国重点大学", // 成员简介
                "https://www.bit.edu.cn/logo.png", // Logo URL
                "https://www.bit.edu.cn", // 网站
                "" // 创建时间(自动生成)
            };
            
            for (int i = 0; i < exampleData.length; i++) {
                Cell cell = exampleRow.createCell(i);
                cell.setCellValue(exampleData[i]);
                cell.setCellStyle(exampleStyle);
            }
            
            // 添加第二个示例数据行
            Row exampleRow2 = dataSheet.createRow(2);
            String[] exampleData2 = {
                "", // ID(导入时忽略)
                "1", // 联盟ID*
                "印尼大学", // 成员名称*
                "indonesia_university", // 成员类型*
                "", // 加入时间(自动生成)
                "active", // 成员状态
                "印尼大学是印度尼西亚最古老的高等教育机构之一", // 成员简介
                "https://www.ui.ac.id/logo.png", // Logo URL
                "https://www.ui.ac.id", // 网站
                "" // 创建时间(自动生成)
            };
            
            for (int i = 0; i < exampleData2.length; i++) {
                Cell cell = exampleRow2.createCell(i);
                cell.setCellValue(exampleData2[i]);
                cell.setCellStyle(exampleStyle);
            }
            
            // 创建说明工作表
            Sheet instructionSheet = workbook.createSheet("导入说明");
            instructionSheet.setColumnWidth(0, 2000);
            instructionSheet.setColumnWidth(1, 8000);
            
            // 添加说明内容
            String[][] instructions = {
                {"字段名称", "说明"},
                {"ID", "导入时请保持为空，系统会自动生成"},
                {"联盟ID*", "必填项，请填写有效的联盟ID（数字）"},
                {"成员名称*", "必填项，成员机构的完整名称"},
                {"成员类型*", "必填项，可选值：china_university(中国高校)、indonesia_university(印尼高校)、china_company(中资企业)"},
                {"加入时间", "可选，留空则使用当前时间，格式：YYYY-MM-DD"},
                {"成员状态", "可选，默认为active，可选值：active(活跃)、inactive(暂停)"},
                {"成员简介", "可选，成员机构的详细介绍"},
                {"Logo URL", "可选，成员机构Logo图片的网络地址"},
                {"网站", "可选，成员机构的官方网站地址"},
                {"创建时间", "导入时请保持为空，系统会自动生成"},
                {"", ""},
                {"重要提示", ""},
                {"1.", "带*号的字段为必填项，不能为空"},
                {"2.", "成员类型必须从指定选项中选择"},
                {"3.", "联盟ID必须是有效的数字"},
                {"4.", "日期格式请使用：YYYY-MM-DD（如：2024-01-15）"},
                {"5.", "网站地址请包含完整的URL（如：https://www.example.com）"},
                {"6.", "单次导入建议不超过1000条记录"},
                {"7.", "导入前请确保数据格式正确，避免导入失败"},
                {"8.", "绿色背景行为示例数据，可参考填写格式"}
            };
            
            for (int i = 0; i < instructions.length; i++) {
                Row row = instructionSheet.createRow(i);
                for (int j = 0; j < instructions[i].length; j++) {
                    Cell cell = row.createCell(j);
                    cell.setCellValue(instructions[i][j]);
                    if (i == 0) {
                        cell.setCellStyle(headerStyle);
                    }
                }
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
    public List<Map<String, Object>> getMemberGrowthTrend(String period, Integer limit) {
        try {
            List<Map<String, Object>> result = new ArrayList<>();
            
            // 根据时间周期构建SQL查询
            String dateFormat;
            String dateGroupBy;
            
            switch (period.toLowerCase()) {
                case "year":
                    dateFormat = "%Y";
                    dateGroupBy = "YEAR(join_date)";
                    break;
                case "quarter":
                    dateFormat = "%Y-Q%q";
                    dateGroupBy = "YEAR(join_date), QUARTER(join_date)";
                    break;
                case "month":
                default:
                    dateFormat = "%Y-%m";
                    dateGroupBy = "YEAR(join_date), MONTH(join_date)";
                    break;
            }
            
            // 构建查询SQL
            String sql = String.format(
                "SELECT " +
                "  DATE_FORMAT(join_date, '%s') as period, " +
                "  SUM(CASE WHEN type = 'china_university' THEN 1 ELSE 0 END) as china_university, " +
                "  SUM(CASE WHEN type = 'indonesia_university' THEN 1 ELSE 0 END) as indonesia_university, " +
                "  SUM(CASE WHEN type = 'china_company' THEN 1 ELSE 0 END) as china_company, " +
                "  COUNT(*) as total " +
                "FROM alliance_member " +
                "WHERE join_date IS NOT NULL " +
                "GROUP BY %s " +
                "ORDER BY %s DESC " +
                "LIMIT ?",
                dateFormat, dateGroupBy, dateGroupBy
            );
            
            // 执行查询
            List<Map<String, Object>> queryResult = baseMapper.selectMaps(
                new QueryWrapper<AllianceMember>()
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
                    
                    emptyData.put("china_university", 0);
                    emptyData.put("indonesia_university", 0);
                    emptyData.put("china_company", 0);
                    emptyData.put("total", 0);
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
            log.error("获取成员增长趋势失败", e);
            throw new RuntimeException("获取成员增长趋势失败: " + e.getMessage(), e);
        }
    }
}
package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.indochina.platform.entity.Student;
import com.indochina.platform.entity.User;
import com.indochina.platform.enums.UserType;
import com.indochina.platform.mapper.StudentMapper;
import com.indochina.platform.service.StudentService;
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
 * 留学生业务逻辑实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StudentServiceImpl extends BaseServiceImpl<StudentMapper, Student> implements StudentService {

    private final UserService userService;

    @Override
    public IPage<Student> getStudentPage(Page<Student> page, String name, String nationality,
                                        String chineseLevel, String educationLevel, String status,
                                        String school, String major, Boolean ownerOnly,
                                        Long currentUserId, Boolean maskSensitive) {
        
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        
        // 基本条件查询
        wrapper.like(StringUtils.hasText(name), Student::getName, name)
               .eq(StringUtils.hasText(nationality), Student::getNationality, nationality)
               .eq(StringUtils.hasText(chineseLevel), Student::getChineseLevel, chineseLevel)
               .eq(StringUtils.hasText(educationLevel), Student::getEducationLevel, educationLevel)
               .eq(StringUtils.hasText(status), Student::getStatus, status)
               .like(StringUtils.hasText(school), Student::getSchool, school)
               .like(StringUtils.hasText(major), Student::getMajor, major);
        
        // 数据权限控制
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            // 只查询自己的数据
            wrapper.and(w -> w.eq(Student::getUserId, currentUserId)
                             .or()
                             .eq(Student::getCreateBy, currentUserId));
        }
        
        // 排序
        wrapper.orderByDesc(Student::getCreateTime);
        
        IPage<Student> result = this.page(page, wrapper);
        
        // 敏感信息脱敏
        if (maskSensitive != null && maskSensitive) {
            result.getRecords().forEach(student -> maskSensitiveInfo(student, currentUserId));
        }
        
        return result;
    }

    @Override
    public Student getStudentById(Long id, Long currentUserId, Boolean maskSensitive) {
        Student student = this.getById(id);
        if (student == null) {
            return null;
        }
        
        // 敏感信息脱敏
        if (maskSensitive != null && maskSensitive) {
            student = maskSensitiveInfo(student, currentUserId);
        }
        
        return student;
    }

    @Override
    public Student getStudentByUserId(Long userId, Boolean maskSensitive) {
        Student student = baseMapper.selectByUserId(userId);
        if (student == null) {
            return null;
        }
        
        // 敏感信息脱敏
        if (maskSensitive != null && maskSensitive) {
            student = maskSensitiveInfo(student, userId);
        }
        
        return student;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createStudent(Student student, Long currentUserId) {
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        
        log.info("创建留学生简历 - 用户ID: {}, 用户类型: {}", currentUserId, currentUser.getUserType());
        
        // 检查是否已存在简历
        Student existingStudent = baseMapper.selectByUserId(currentUserId);
        if (existingStudent != null) {
            throw new IllegalArgumentException("您已经提交过简历，一个用户只能有一份简历");
        }
        
        // 设置用户ID和默认状态
        student.setUserId(currentUserId);
        student.setStatus(Student.ResumeStatus.PENDING);
        
        log.info("准备保存学生信息，用户ID: {}", currentUserId);
        boolean saveResult = this.save(student);
        log.info("保存学生信息结果: {}, 学生ID: {}", saveResult, student.getId());
        return saveResult;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStudent(Student student, Long currentUserId) {
        if (!hasPermission(student.getId(), currentUserId)) {
            throw new AccessDeniedException("无权限修改此留学生信息");
        }
        
        log.info("准备更新学生信息，学生ID: {}, 用户ID: {}", student.getId(), currentUserId);
        boolean result = this.updateById(student);
        log.info("更新学生信息结果: {}", result);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteStudent(Long id, Long currentUserId) {
        if (!hasPermission(id, currentUserId)) {
            throw new AccessDeniedException("无权限删除此留学生信息");
        }
        
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteStudents(List<Long> ids, Long currentUserId) {
        // 检查权限
        for (Long id : ids) {
            if (!hasPermission(id, currentUserId)) {
                throw new AccessDeniedException("无权限删除部分留学生信息");
            }
        }
        
        return this.removeByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reviewResume(Long id, String status, String reviewNotes, Long currentUserId) {
        // 检查审核权限
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null || 
            (!UserType.ADMIN.equals(currentUser.getUserType()) && 
             !UserType.SUPER_ADMIN.equals(currentUser.getUserType()))) {
            throw new AccessDeniedException("无权限审核简历");
        }
        
        Student student = this.getById(id);
        if (student == null) {
            throw new IllegalArgumentException("留学生信息不存在");
        }
        
        // 更新审核信息
        try {
            student.setStatus(Student.ResumeStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("无效的审核状态: " + status);
        }
        student.setReviewNotes(reviewNotes);
        student.setReviewedBy(currentUserId);
        student.setReviewedAt(LocalDateTime.now());
        
        return this.updateById(student);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchReviewResumes(List<Long> ids, String status, String reviewNotes, Long currentUserId) {
        // 检查审核权限
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null || 
            (!UserType.ADMIN.equals(currentUser.getUserType()) && 
             !UserType.SUPER_ADMIN.equals(currentUser.getUserType()))) {
            throw new AccessDeniedException("无权限审核简历");
        }
        
        return baseMapper.batchUpdateReviewStatus(ids, status, reviewNotes, currentUserId) > 0;
    }

    @Override
    public IPage<Student> getResumeList(Page<Student> page, String status, Long currentUserId) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(status)) {
            wrapper.eq(Student::getStatus, status);
        }
        
        wrapper.orderByDesc(Student::getCreateTime);
        
        return this.page(page, wrapper);
    }

    @Override
    public Map<String, Object> getStatistics(Long currentUserId, Boolean ownerOnly) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 基础统计
            Long totalCount;
            if (ownerOnly != null && ownerOnly && currentUserId != null) {
                LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
                wrapper.and(w -> w.eq(Student::getUserId, currentUserId)
                                 .or()
                                 .eq(Student::getCreateBy, currentUserId));
                totalCount = this.count(wrapper);
            } else {
                totalCount = this.count();
            }
            result.put("totalCount", totalCount);
            
            // 待审核数量
            Long pendingCount = baseMapper.selectPendingCount();
            result.put("pendingCount", pendingCount);
            
            // 按状态统计
            List<Map<String, Object>> statusStats = baseMapper.selectStatusStats(
                ownerOnly != null && ownerOnly ? currentUserId : null);
            result.put("statusStats", statusStats);
            
            // 按中文水平统计
            List<Map<String, Object>> chineseLevelStats = baseMapper.selectChineseLevelStats(
                ownerOnly != null && ownerOnly ? currentUserId : null);
            result.put("chineseLevelStats", chineseLevelStats);
            
            // 按学历层次统计
            List<Map<String, Object>> educationLevelStats = baseMapper.selectEducationLevelStats(
                ownerOnly != null && ownerOnly ? currentUserId : null);
            result.put("educationLevelStats", educationLevelStats);
            
            // 按国籍统计（前10）
            List<Map<String, Object>> nationalityStats = baseMapper.selectNationalityStats(
                ownerOnly != null && ownerOnly ? currentUserId : null);
            result.put("nationalityStats", nationalityStats.stream().limit(10).collect(Collectors.toList()));
            
            // 最近提交的简历
            List<Student> recentSubmissions = baseMapper.selectRecentSubmissions(5);
            result.put("recentSubmissions", recentSubmissions);
            
        } catch (Exception e) {
            log.error("获取留学生统计数据失败", e);
            throw new RuntimeException("获取统计数据失败: " + e.getMessage());
        }
        
        return result;
    }

    @Override
    public boolean hasPermission(Long studentId, Long currentUserId) {
        if (currentUserId == null || studentId == null) {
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
        
        // 获取留学生信息
        Student student = this.getById(studentId);
        if (student == null) {
            return false;
        }
        
        // 留学生用户只能操作自己的数据
        if (UserType.STUDENT.equals(currentUser.getUserType())) {
            return Objects.equals(student.getUserId(), currentUserId);
        }
        
        // 其他用户类型检查创建者权限
        return Objects.equals(student.getCreateBy(), currentUserId) || 
               Objects.equals(student.getUserId(), currentUserId);
    }

    @Override
    public Student maskSensitiveInfo(Student student, Long currentUserId) {
        if (student == null) {
            return null;
        }
        
        // 获取当前用户信息
        User currentUser = userService.getById(currentUserId);
        if (currentUser == null) {
            return student;
        }
        
        // 超级管理员和管理员可以查看所有信息
        if (UserType.SUPER_ADMIN.equals(currentUser.getUserType()) || 
            UserType.ADMIN.equals(currentUser.getUserType())) {
            return student;
        }
        
        // 留学生用户可以查看自己的完整信息
        if (UserType.STUDENT.equals(currentUser.getUserType()) && 
            Objects.equals(student.getUserId(), currentUserId)) {
            return student;
        }
        
        // 其他情况需要脱敏
        Student maskedStudent = new Student();
        // 复制基本信息
        maskedStudent.setId(student.getId());
        maskedStudent.setName(student.getName());
        maskedStudent.setGender(student.getGender());
        maskedStudent.setNationality(student.getNationality());
        maskedStudent.setSchool(student.getSchool());
        maskedStudent.setEnrollmentYear(student.getEnrollmentYear());
        maskedStudent.setGraduationYear(student.getGraduationYear());
        maskedStudent.setEducationLevel(student.getEducationLevel());
        maskedStudent.setMajor(student.getMajor());
        maskedStudent.setChineseLevel(student.getChineseLevel());
        maskedStudent.setCareerGoal(student.getCareerGoal());
        maskedStudent.setSkills(student.getSkills());
        maskedStudent.setStatus(student.getStatus());
        maskedStudent.setCreateTime(student.getCreateTime());
        maskedStudent.setUpdateTime(student.getUpdateTime());
        
        // 脱敏敏感信息
        if (StringUtils.hasText(student.getEmail())) {
            String email = student.getEmail();
            int atIndex = email.indexOf('@');
            if (atIndex > 2) {
                maskedStudent.setEmail(email.substring(0, 2) + "***" + email.substring(atIndex));
            } else {
                maskedStudent.setEmail("***" + email.substring(atIndex));
            }
        }
        
        if (StringUtils.hasText(student.getPhone())) {
            String phone = student.getPhone();
            if (phone.length() > 7) {
                maskedStudent.setPhone(phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4));
            } else {
                maskedStudent.setPhone("****");
            }
        }
        
        // 不显示期望薪资
        maskedStudent.setExpectedSalary(null);
        
        return maskedStudent;
    }

    @Override
    public byte[] exportToExcel(String name, String nationality, String chineseLevel,
                               String educationLevel, String status, String school, String major,
                               Boolean ownerOnly, Long currentUserId, Boolean maskSensitive) throws Exception {
        
        // 查询数据
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(name), Student::getName, name)
               .eq(StringUtils.hasText(nationality), Student::getNationality, nationality)
               .eq(StringUtils.hasText(chineseLevel), Student::getChineseLevel, chineseLevel)
               .eq(StringUtils.hasText(educationLevel), Student::getEducationLevel, educationLevel)
               .eq(StringUtils.hasText(status), Student::getStatus, status)
               .like(StringUtils.hasText(school), Student::getSchool, school)
               .like(StringUtils.hasText(major), Student::getMajor, major);
        
        if (ownerOnly != null && ownerOnly && currentUserId != null) {
            wrapper.and(w -> w.eq(Student::getUserId, currentUserId)
                             .or()
                             .eq(Student::getCreateBy, currentUserId));
        }
        
        wrapper.orderByDesc(Student::getCreateTime);
        
        List<Student> students = this.list(wrapper);
        
        // 敏感信息脱敏
        if (maskSensitive != null && maskSensitive) {
            students = students.stream()
                    .map(student -> maskSensitiveInfo(student, currentUserId))
                    .collect(Collectors.toList());
        }
        
        // 创建Excel工作簿
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("留学生信息");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"姓名", "性别", "国籍", "邮箱", "电话", "学校", "入学年份", "毕业年份", 
                               "学历层次", "专业", "中文水平", "职业目标", "期望薪资", "技能", "简历状态", "创建时间"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 填充数据
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (int i = 0; i < students.size(); i++) {
                Student student = students.get(i);
                Row row = sheet.createRow(i + 1);
                
                row.createCell(0).setCellValue(student.getName());
                row.createCell(1).setCellValue(student.getGender() != null ? student.getGender().name() : "");
                row.createCell(2).setCellValue(student.getNationality());
                row.createCell(3).setCellValue(student.getEmail());
                row.createCell(4).setCellValue(student.getPhone());
                row.createCell(5).setCellValue(student.getSchool());
                row.createCell(6).setCellValue(student.getEnrollmentYear() != null ? student.getEnrollmentYear() : 0);
                row.createCell(7).setCellValue(student.getGraduationYear() != null ? student.getGraduationYear() : 0);
                row.createCell(8).setCellValue(student.getEducationLevel() != null ? student.getEducationLevel().name() : "");
                row.createCell(9).setCellValue(student.getMajor());
                row.createCell(10).setCellValue(student.getChineseLevel() != null ? student.getChineseLevel().name() : "");
                row.createCell(11).setCellValue(student.getCareerGoal());
                row.createCell(12).setCellValue(student.getExpectedSalary() != null ? student.getExpectedSalary() : "");
                row.createCell(13).setCellValue(student.getSkills());
                row.createCell(14).setCellValue(student.getStatus() != null ? student.getStatus().name() : "");
                row.createCell(15).setCellValue(student.getCreateTime() != null ? student.getCreateTime().format(formatter) : "");
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 转换为字节数组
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
        int totalCount = 0;
        
        try (XSSFWorkbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            
            // 跳过标题行
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                totalCount++;
                
                try {
                    Student student = new Student();
                    student.setName(getCellStringValue(row.getCell(0)));
                    
                    String genderStr = getCellStringValue(row.getCell(1));
                    if (StringUtils.hasText(genderStr)) {
                        try {
                            student.setGender(Student.Gender.valueOf(genderStr.toUpperCase()));
                        } catch (IllegalArgumentException e) {
                            student.setGender(Student.Gender.MALE);
                        }
                    }
                    
                    student.setNationality(getCellStringValue(row.getCell(2)));
                    student.setEmail(getCellStringValue(row.getCell(3)));
                    student.setPhone(getCellStringValue(row.getCell(4)));
                    student.setSchool(getCellStringValue(row.getCell(5)));
                    
                    String enrollmentYear = getCellStringValue(row.getCell(6));
                    if (StringUtils.hasText(enrollmentYear)) {
                        student.setEnrollmentYear(Integer.parseInt(enrollmentYear));
                    }
                    
                    String graduationYear = getCellStringValue(row.getCell(7));
                    if (StringUtils.hasText(graduationYear)) {
                        student.setGraduationYear(Integer.parseInt(graduationYear));
                    }
                    
                    String educationLevelStr = getCellStringValue(row.getCell(8));
                    if (StringUtils.hasText(educationLevelStr)) {
                        try {
                            student.setEducationLevel(Student.EducationLevel.valueOf(educationLevelStr.toUpperCase()));
                        } catch (IllegalArgumentException e) {
                            student.setEducationLevel(Student.EducationLevel.BACHELOR);
                        }
                    }
                    student.setMajor(getCellStringValue(row.getCell(9)));
                    
                    String chineseLevelStr = getCellStringValue(row.getCell(10));
                    if (StringUtils.hasText(chineseLevelStr)) {
                        try {
                            student.setChineseLevel(Student.ChineseLevel.valueOf(chineseLevelStr.toUpperCase()));
                        } catch (IllegalArgumentException e) {
                            student.setChineseLevel(Student.ChineseLevel.BEGINNER);
                        }
                    }
                    
                    student.setCareerGoal(getCellStringValue(row.getCell(11)));
                    
                    String expectedSalary = getCellStringValue(row.getCell(12));
                    if (StringUtils.hasText(expectedSalary)) {
                        student.setExpectedSalary(expectedSalary);
                    }
                    
                    student.setSkills(getCellStringValue(row.getCell(13)));
                    student.setStatus(Student.ResumeStatus.PENDING);
                    
                    // 保存
                    if (this.save(student)) {
                        successCount++;
                    } else {
                        errors.add("第" + (i + 1) + "行：保存失败");
                    }
                    
                } catch (Exception e) {
                    errors.add("第" + (i + 1) + "行：" + e.getMessage());
                }
            }
            
        } catch (IOException e) {
            throw new RuntimeException("读取Excel文件失败: " + e.getMessage());
        }
        
        result.put("totalCount", totalCount);
        result.put("successCount", successCount);
        result.put("errorCount", totalCount - successCount);
        result.put("errors", errors);
        
        return result;
    }

    @Override
    public byte[] generateImportTemplate() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("留学生信息模板");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {"姓名*", "性别", "国籍*", "邮箱*", "电话", "学校*", "入学年份", "毕业年份", 
                               "学历层次*", "专业*", "中文水平*", "职业目标", "期望薪资", "技能"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // 创建示例行
            Row exampleRow = sheet.createRow(1);
            String[] examples = {"张三", "男", "中国", "zhangsan@example.com", "13800138000", "北京大学", "2020", "2024", 
                                "本科", "计算机科学与技术", "HSK6", "软件工程师", "8000", "Java,Python,数据库"};
            
            for (int i = 0; i < examples.length; i++) {
                Cell cell = exampleRow.createCell(i);
                cell.setCellValue(examples[i]);
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 转换为字节数组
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
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return DateTimeFormatter.ofPattern("yyyy-MM-dd").format(
                        cell.getLocalDateTimeCellValue().toLocalDate());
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
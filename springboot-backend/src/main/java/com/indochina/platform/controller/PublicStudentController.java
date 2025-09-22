package com.indochina.platform.controller;

import com.indochina.platform.common.R;
import com.indochina.platform.entity.Student;
import com.indochina.platform.service.StudentService;
import com.indochina.platform.utils.DataDesensitizationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 公开学生信息控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/public/students")
@RequiredArgsConstructor
public class PublicStudentController {

    private final StudentService studentService;
    private final DataDesensitizationUtils dataDesensitizationUtils;

    /**
     * 公开接口：获取学生列表（脱敏数据）
     */
    @GetMapping
    public R<List<Student>> getPublicStudents() {
        try {
            List<Student> students = studentService.list();
            // 对敏感数据进行脱敏处理
            List<Student> desensitizedStudents = students.stream()
                    .map(dataDesensitizationUtils::desensitizeStudent)
                    .toList();
            return R.success(desensitizedStudents);
        } catch (Exception e) {
            log.error("获取公开学生列表失败", e);
            return R.error("获取学生列表失败");
        }
    }

    /**
     * 公开接口：获取学生统计信息
     */
    @GetMapping("/statistics")
    public R<Map<String, Object>> getStudentStatistics() {
        try {
            // 公开接口不需要用户ID，传入null，ownerOnly设为false
            Map<String, Object> statistics = studentService.getStatistics(null, false);
            return R.success(statistics);
        } catch (Exception e) {
            log.error("获取学生统计信息失败", e);
            return R.error("获取统计信息失败");
        }
    }
}
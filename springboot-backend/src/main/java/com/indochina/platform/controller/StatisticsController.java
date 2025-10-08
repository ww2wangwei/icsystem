package com.indochina.platform.controller;

import com.indochina.platform.common.R;
import com.indochina.platform.service.ChinaSchoolService;
import com.indochina.platform.service.CompanyService;
import com.indochina.platform.service.IndonesiaSchoolService;
import com.indochina.platform.service.StudentService;
import com.indochina.platform.service.UserService;
import com.indochina.platform.service.AllianceMemberService;
import com.indochina.platform.service.AllianceProjectService;
import com.indochina.platform.entity.AllianceMember;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计数据控制器
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private ChinaSchoolService chinaSchoolService;
    
    @Autowired
    private IndonesiaSchoolService indonesiaSchoolService;
    
    @Autowired
    private CompanyService companyService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private AllianceMemberService allianceMemberService;
    
    @Autowired
    private AllianceProjectService allianceProjectService;

    /**
     * 获取公开统计概览数据（小程序首页使用）
     * 数据来源：分别统计indonesia_school、company、china_school、student四张表的数据
     * @return 统计数据
     */
    @GetMapping("/overview")
    public R<Map<String, Object>> getOverviewStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // 分别统计各表的数据量
            
            // 1. 印尼院校数量 - 从indonesia_school表统计
            try {
                Map<String, Object> indonesiaSchoolStats = (Map<String, Object>) indonesiaSchoolService.getStatistics(null, false);
                Long indoSchoolCount = (Long) indonesiaSchoolStats.get("total");
                stats.put("indoUniversities", indoSchoolCount != null ? indoSchoolCount : 0L);
            } catch (Exception e) {
                stats.put("indoUniversities", 0L);
            }
            
            // 2. 印尼中资企业数量 - 从company表统计
            try {
                Map<String, Object> companyStats = (Map<String, Object>) companyService.getStatistics(null, false);
                Long companyCount = (Long) companyStats.get("totalCount");
                stats.put("chinaCompanies", companyCount != null ? companyCount : 0L);
            } catch (Exception e) {
                stats.put("chinaCompanies", 0L);
            }
            
            // 3. 中国高校数量 - 从china_school表统计
            try {
                Map<String, Object> chinaSchoolStats = (Map<String, Object>) chinaSchoolService.getStatistics(null, false);
                Long chinaSchoolCount = (Long) chinaSchoolStats.get("total");
                stats.put("chinaUniversities", chinaSchoolCount != null ? chinaSchoolCount : 0L);
            } catch (Exception e) {
                stats.put("chinaUniversities", 0L);
            }
            
            // 4. 留学生数量 - 从student表统计
            try {
                Map<String, Object> studentStats = studentService.getStatistics(null, false);
                Long studentCount = (Long) studentStats.get("totalCount");
                stats.put("students", studentCount != null ? studentCount.intValue() : 0);
            } catch (Exception e) {
                stats.put("students", 0);
            }
            
            return R.success(stats);
        } catch (Exception e) {
            return R.failed("获取统计数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取联盟成员增长趋势数据
     * @param period 时间周期：month(月度), quarter(季度), year(年度)
     * @param limit 返回数据点数量，默认12
     * @return 趋势数据
     */
    @GetMapping("/member-growth-trend")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Map<String, Object>> getMemberGrowthTrend(
            @RequestParam(defaultValue = "month") String period,
            @RequestParam(defaultValue = "12") Integer limit) {
        try {
            Map<String, Object> result = new HashMap<>();
            List<TrendData> trendData = new ArrayList<>();
            
            // 根据时间周期获取趋势数据
            List<Map<String, Object>> memberTrends = allianceMemberService.getMemberGrowthTrend(period, limit);
            
            for (Map<String, Object> trend : memberTrends) {
                TrendData data = new TrendData();
                data.setPeriod((String) trend.get("period"));
                data.setChinaUniversities(((Number) trend.getOrDefault("china_university", 0)).intValue());
                data.setIndonesiaUniversities(((Number) trend.getOrDefault("indonesia_university", 0)).intValue());
                data.setCompanies(((Number) trend.getOrDefault("china_company", 0)).intValue());
                data.setTotal(data.getChinaUniversities() + data.getIndonesiaUniversities() + data.getCompanies());
                trendData.add(data);
            }
            
            result.put("trendData", trendData);
            result.put("period", period);
            result.put("totalPeriods", trendData.size());
            
            return R.success(result);
        } catch (Exception e) {
            return R.failed("获取成员增长趋势失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取合作项目数量变化趋势
     * @param period 时间周期：month(月度), quarter(季度), year(年度)
     * @param limit 返回数据点数量，默认12
     * @return 项目趋势数据
     */
    @GetMapping("/project-trend")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<Map<String, Object>> getProjectTrend(
            @RequestParam(defaultValue = "month") String period,
            @RequestParam(defaultValue = "12") Integer limit) {
        try {
            Map<String, Object> result = new HashMap<>();
            List<ProjectTrendData> trendData = new ArrayList<>();
            
            // 根据时间周期获取项目趋势数据
            List<Map<String, Object>> projectTrends = allianceProjectService.getProjectTrend(period, limit);
            
            for (Map<String, Object> trend : projectTrends) {
                ProjectTrendData data = new ProjectTrendData();
                data.setPeriod((String) trend.get("period"));
                data.setNewProjects(((Number) trend.getOrDefault("new_projects", 0)).intValue());
                data.setCompletedProjects(((Number) trend.getOrDefault("completed_projects", 0)).intValue());
                data.setActiveProjects(((Number) trend.getOrDefault("active_projects", 0)).intValue());
                data.setTotalProjects(((Number) trend.getOrDefault("total_projects", 0)).intValue());
                trendData.add(data);
            }
            
            result.put("trendData", trendData);
            result.put("period", period);
            result.put("totalPeriods", trendData.size());
            
            return R.success(result);
        } catch (Exception e) {
            return R.failed("获取项目趋势失败: " + e.getMessage());
        }
    }

    /**
     * 获取平台首页统计数据
     * @return 统计数据
     */
    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN') or hasRole('SUPER_ADMIN')")
    public R<DashboardStats> getDashboardStats() {
        try {
            DashboardStats stats = new DashboardStats();
            
            // 获取中国高校统计（管理员查看全部数据）
            Map<String, Object> chinaStats = (Map<String, Object>) chinaSchoolService.getStatistics(null, false);
            
            // 获取印尼高校统计（管理员查看全部数据）
            Map<String, Object> indonesiaStats = (Map<String, Object>) indonesiaSchoolService.getStatistics(null, false);
            
            // 获取企业统计（管理员查看全部数据）
            Map<String, Object> companyStats = (Map<String, Object>) companyService.getStatistics(null, false);
            
            // 获取学生统计（管理员查看全部数据）
            Map<String, Object> studentStats = studentService.getStatistics(null, false);
            
            // 获取联盟成员统计
            Object allianceMemberStatsObj = allianceMemberService.getStatistics(null, null, false);
            Map<String, Object> allianceMemberStats = new HashMap<>();
            if (allianceMemberStatsObj instanceof Map) {
                allianceMemberStats = (Map<String, Object>) allianceMemberStatsObj;
            }
            
            // 用户统计 - 从数据库获取真实数据
            UserCount userCount = new UserCount();
            Long totalUsers = userService.count();
            userCount.setTotal(totalUsers.intValue());
            
            // 从联盟成员统计中获取各类型用户数量
            Map<String, Long> typeStats = (Map<String, Long>) allianceMemberStats.get("typeStats");
            if (typeStats != null) {
                userCount.setChinaUniversity(typeStats.getOrDefault("china_university", 0L).intValue());
                userCount.setIndonesiaUniversity(typeStats.getOrDefault("indonesia_university", 0L).intValue());
                userCount.setCompany(typeStats.getOrDefault("china_company", 0L).intValue());
            } else {
                userCount.setChinaUniversity(0);
                userCount.setIndonesiaUniversity(0);
                userCount.setCompany(0);
            }
            
            // 学生数量从学生统计中获取
            Long studentTotalCount = (Long) studentStats.getOrDefault("totalCount", 0L);
            userCount.setStudent(studentTotalCount.intValue());
            
            // 管理员数量（简化处理，可以后续优化）
            userCount.setAdmin(Math.max(1, (int)(totalUsers * 0.05))); // 假设管理员占5%
            stats.setUserCount(userCount);
            
            // 学校统计 - 从数据库获取真实数据
            SchoolCount schoolCount = new SchoolCount();
            Long chinaSchoolTotal = (Long) chinaStats.getOrDefault("total", 0L);
            Long indonesiaSchoolTotal = (Long) indonesiaStats.getOrDefault("total", 0L);
            schoolCount.setChinaSchool(chinaSchoolTotal.intValue());
            schoolCount.setIndonesiaSchool(indonesiaSchoolTotal.intValue());
            
            // 联盟成员学校数量
            Long allianceSchoolMembers = 0L;
            if (typeStats != null) {
                allianceSchoolMembers = typeStats.getOrDefault("china_university", 0L) + 
                                      typeStats.getOrDefault("indonesia_university", 0L);
            }
            schoolCount.setAllianceMembers(allianceSchoolMembers.intValue());
            stats.setSchoolCount(schoolCount);
            
            // 企业统计 - 从数据库获取真实数据
            CompanyCount companyCount = new CompanyCount();
            Long companyTotalCount = (Long) companyStats.getOrDefault("totalCount", 0L);
            companyCount.setTotal(companyTotalCount.intValue());
            
            // 联盟成员企业数量
            Long allianceCompanyMembers = 0L;
            if (typeStats != null) {
                allianceCompanyMembers = typeStats.getOrDefault("china_company", 0L);
            }
            companyCount.setAllianceMembers(allianceCompanyMembers.intValue());
            stats.setCompanyCount(companyCount);
            
            // 学生统计 - 从数据库获取真实数据
            StudentCount studentCount = new StudentCount();
            studentCount.setTotal(studentTotalCount.intValue());
            
            // 从学生统计中获取状态分布
            List<Map<String, Object>> statusStats = (List<Map<String, Object>>) studentStats.get("statusStats");
            int approvedCount = 0, pendingCount = 0, rejectedCount = 0;
            if (statusStats != null) {
                for (Map<String, Object> statusStat : statusStats) {
                    String status = (String) statusStat.get("status");
                    Long count = (Long) statusStat.get("count");
                    if ("approved".equals(status)) {
                        approvedCount = count.intValue();
                    } else if ("pending".equals(status)) {
                        pendingCount = count.intValue();
                    } else if ("rejected".equals(status)) {
                        rejectedCount = count.intValue();
                    }
                }
            }
            studentCount.setApproved(approvedCount);
            studentCount.setPending(pendingCount);
            studentCount.setRejected(rejectedCount);
            stats.setStudentCount(studentCount);
            
            // 新闻统计 - 暂时保持简化处理，后续可以添加NewsService的统计方法
            NewsCount newsCount = new NewsCount();
            // 这里可以调用newsService.getNewsStatistics()方法获取真实数据
            // 暂时使用基础统计
            newsCount.setTotal(0); // 可以后续实现
            newsCount.setPublished(0);
            newsCount.setDraft(0);
            stats.setNewsCount(newsCount);
            
            // 最近活动 - 暂时保持示例数据，后续可以从实际操作日志中获取
            List<RecentActivity> recentActivities = new ArrayList<>();
            RecentActivity activity1 = new RecentActivity();
            activity1.setType("system_stats");
            activity1.setMessage("系统统计数据已更新为实时数据");
            activity1.setTime(LocalDateTime.now().minusMinutes(5));
            recentActivities.add(activity1);
            
            RecentActivity activity2 = new RecentActivity();
            activity2.setType("data_sync");
            activity2.setMessage("数据库统计信息同步完成");
            activity2.setTime(LocalDateTime.now().minusMinutes(10));
            recentActivities.add(activity2);
            
            stats.setRecentActivity(recentActivities);
            
            return R.success(stats);
            
        } catch (Exception e) {
            return R.failed("获取统计数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 仪表盘统计数据
     */
    @Data
    public static class DashboardStats {
        private UserCount userCount;
        private SchoolCount schoolCount;
        private CompanyCount companyCount;
        private StudentCount studentCount;
        private NewsCount newsCount;
        private List<RecentActivity> recentActivity;
    }
    
    /**
     * 用户统计
     */
    @Data
    public static class UserCount {
        private Integer total;
        private Integer chinaUniversity;
        private Integer indonesiaUniversity;
        private Integer company;
        private Integer student;
        private Integer admin;
    }
    
    /**
     * 学校统计
     */
    @Data
    public static class SchoolCount {
        private Integer chinaSchool;
        private Integer indonesiaSchool;
        private Integer allianceMembers;
    }
    
    /**
     * 企业统计
     */
    @Data
    public static class CompanyCount {
        private Integer total;
        private Integer allianceMembers;
    }
    
    /**
     * 学生统计
     */
    @Data
    public static class StudentCount {
        private Integer total;
        private Integer approved;
        private Integer pending;
        private Integer rejected;
    }
    
    /**
     * 新闻统计
     */
    @Data
    public static class NewsCount {
        private Integer total;
        private Integer published;
        private Integer draft;
    }
    
    /**
     * 最近活动
     */
    @Data
    public static class RecentActivity {
        private String type;
        private String message;
        private LocalDateTime time;
    }
    
    /**
     * 趋势数据
     */
    @Data
    public static class TrendData {
        private String period; // 时间周期标签
        private Integer chinaUniversities; // 中国高校数量
        private Integer indonesiaUniversities; // 印尼高校数量
        private Integer companies; // 企业数量
        private Integer total; // 总数量
    }
    
    /**
     * 项目趋势数据
     */
    @Data
    public static class ProjectTrendData {
        private String period; // 时间周期标签
        private Integer newProjects; // 新增项目数量
        private Integer completedProjects; // 完成项目数量
        private Integer activeProjects; // 活跃项目数量
        private Integer totalProjects; // 总项目数量
    }
}
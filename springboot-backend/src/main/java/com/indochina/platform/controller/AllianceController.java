package com.indochina.platform.controller;

import com.indochina.platform.common.R;
import com.indochina.platform.entity.AllianceProject;
import com.indochina.platform.service.AllianceProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 联盟相关数据控制器
 * 提供组织结构、成员分类、项目分类等基础数据接口
 */
@Slf4j
@RestController
@RequestMapping("/api/alliance")
@CrossOrigin(origins = {"http://localhost:5173", "http://127.0.0.1:5173"}, allowCredentials = "true")
@RequiredArgsConstructor
public class AllianceController {

    private final AllianceProjectService projectService;

    /**
     * 获取联盟组织结构
     */
    @GetMapping("/organization")
    public R<List<Map<String, Object>>> getOrganizationStructure() {
        try {
            List<Map<String, Object>> organizationStructure = Arrays.asList(
                createOrgNode("1", "理事会", "board", null, Arrays.asList(
                    createOrgNode("1-1", "理事长", "chairman", "1", null),
                    createOrgNode("1-2", "副理事长", "vice_chairman", "1", null),
                    createOrgNode("1-3", "理事", "director", "1", null)
                )),
                createOrgNode("2", "秘书处", "secretariat", null, Arrays.asList(
                    createOrgNode("2-1", "秘书长", "secretary_general", "2", null),
                    createOrgNode("2-2", "副秘书长", "deputy_secretary", "2", null),
                    createOrgNode("2-3", "办公室", "office", "2", null)
                )),
                createOrgNode("3", "专业委员会", "committee", null, Arrays.asList(
                    createOrgNode("3-1", "教育委员会", "education_committee", "3", null),
                    createOrgNode("3-2", "产业委员会", "industry_committee", "3", null),
                    createOrgNode("3-3", "国际合作委员会", "international_committee", "3", null)
                ))
            );
            
            log.info("获取联盟组织结构成功，共{}个节点", organizationStructure.size());
            return R.success(organizationStructure);
            
        } catch (Exception e) {
            log.error("获取联盟组织结构失败", e);
            return R.failed("获取组织结构失败: " + e.getMessage());
        }
    }

    /**
     * 获取联盟成员分类
     */
    @GetMapping("/member-categories")
    public R<List<Map<String, Object>>> getMemberCategories() {
        try {
            List<Map<String, Object>> memberCategories = Arrays.asList(
                createCategory("university", "高等院校", "高等教育机构", "#4CAF50"),
                createCategory("company", "企业机构", "参与产教融合的企业和公司", "#2196F3"),
                createCategory("government", "政府机构", "相关政府部门和机构", "#FF9800"),
                createCategory("research", "科研院所", "科研机构和研究院所", "#9C27B0"),
                createCategory("association", "行业协会", "相关行业协会和组织", "#607D8B")
            );
            
            log.info("获取联盟成员分类成功，共{}个分类", memberCategories.size());
            return R.success(memberCategories);
            
        } catch (Exception e) {
            log.error("获取联盟成员分类失败", e);
            return R.failed("获取成员分类失败: " + e.getMessage());
        }
    }

    /**
     * 获取联盟项目分类
     */
    @GetMapping("/project-categories")
    public R<List<Map<String, Object>>> getProjectCategories() {
        try {
            List<Map<String, Object>> projectCategories = Arrays.asList(
                createCategory("education", "教育培训", "人才培养和教育培训项目", "#4CAF50"),
                createCategory("research", "科研合作", "科学研究和技术开发项目", "#2196F3"),
                createCategory("industry", "产业合作", "产业发展和商业合作项目", "#FF9800"),
                createCategory("exchange", "交流访问", "学术交流和人员互访项目", "#9C27B0"),
                createCategory("infrastructure", "基础设施", "基础设施建设和改善项目", "#607D8B"),
                createCategory("innovation", "创新创业", "创新创业和技术转化项目", "#E91E63")
            );
            
            log.info("获取联盟项目分类成功，共{}个分类", projectCategories.size());
            return R.success(projectCategories);
            
        } catch (Exception e) {
            log.error("获取联盟项目分类失败", e);
            return R.failed("获取项目分类失败: " + e.getMessage());
        }
    }

    /**
     * 获取联盟项目列表
     * 为小程序提供项目数据接口
     */
    @GetMapping("/projects")
    public R<List<AllianceProject>> getAllianceProjects(
            @RequestParam(required = false, defaultValue = "1") Long allianceId) {
        try {
            // 允许匿名访问，如果没有登录用户则传入null
            Long currentUserId = null;
            
            List<AllianceProject> projects = projectService.getProjectsByAllianceId(allianceId, currentUserId);
            
            log.info("获取联盟{}项目列表成功，共{}个项目", allianceId, projects.size());
            return R.success(projects);
            
        } catch (Exception e) {
            log.error("获取联盟项目列表失败", e);
            return R.failed("获取项目列表失败: " + e.getMessage());
        }
    }

    /**
     * 创建组织节点
     */
    private Map<String, Object> createOrgNode(String id, String name, String type, String parentId, List<Map<String, Object>> children) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", id);
        node.put("name", name);
        node.put("type", type);
        if (parentId != null) {
            node.put("parentId", parentId);
        }
        if (children != null && !children.isEmpty()) {
            node.put("children", children);
        }
        return node;
    }

    /**
     * 创建分类对象
     */
    private Map<String, Object> createCategory(String code, String name, String description, String color) {
        Map<String, Object> category = new HashMap<>();
        category.put("code", code);
        category.put("name", name);
        category.put("description", description);
        category.put("color", color);
        return category;
    }
}
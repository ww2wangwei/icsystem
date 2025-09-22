package com.indochina.platform.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.indochina.platform.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户对象
     */
    User getUserByUsername(String username);

    /**
     * 根据邮箱查询用户
     * @param email 邮箱
     * @return 用户对象
     */
    User getUserByEmail(String email);

    /**
     * 根据手机号查询用户
     * @param phone 手机号
     * @return 用户对象
     */
    User getUserByPhone(String phone);

    /**
     * 注册用户
     * @param user 用户信息
     * @return 是否注册成功
     */
    boolean register(User user);

    /**
     * 更新用户状态
     * @param userId 用户ID
     * @param status 状态（0-正常，1-禁用）
     * @return 是否更新成功
     */
    boolean updateStatus(Long userId, Integer status);

    /**
     * 重置密码
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 是否重置成功
     */
    boolean resetPassword(Long userId, String newPassword);

    /**
     * 分页查询用户
     * @param page 分页参数
     * @param username 用户名（可选）
     * @param userType 用户类型（可选）
     * @param status 状态（可选）
     * @return 分页结果
     */
    Page<User> pageUsers(Page<User> page, String username, Integer userType, Integer status);

    /**
     * 锁定用户
     * @param userId 用户ID
     * @return 是否锁定成功
     */
    boolean lockUser(Long userId);

    /**
     * 解锁用户
     * @param userId 用户ID
     * @return 是否解锁成功
     */
    boolean unlockUser(Long userId);

    /**
     * 修改密码
     * @param username 用户名
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否修改成功
     */
    boolean changePassword(String username, String oldPassword, String newPassword);

    /**
     * 批量更新用户状态
     * @param userIds 用户ID列表
     * @param status 状态
     * @return 是否更新成功
     */
    boolean batchUpdateStatus(java.util.List<Long> userIds, Integer status);

    /**
     * 批量删除用户（软删除）
     * @param userIds 用户ID列表
     * @return 是否删除成功
     */
    boolean batchDeleteUsers(java.util.List<Long> userIds);
}
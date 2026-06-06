package com.xhs.service;

import com.xhs.entity.BindAccount;
import com.xhs.entity.LoginDevice;
import com.xhs.entity.UserSetting;

import java.util.List;
import java.util.Map;

public interface SettingsService {

    // ===== 通用设置 =====

    /** 获取用户设置（不存在则自动创建默认值） */
    UserSetting getSettings(Long userId);

    /** 更新用户设置 */
    UserSetting updateSettings(Long userId, Integer fontSize, Integer darkMode, Integer useSystemFont, Integer autoRefresh);

    // ===== 第三方绑定 =====

    /** 获取用户的绑定账号列表 */
    List<BindAccount> getBindAccounts(Long userId);

    /** 绑定第三方账号 */
    BindAccount bindAccount(Long userId, Integer bindType, String openId, String nickname, String avatar);

    /** 解绑第三方账号 */
    void unbindAccount(Long userId, Integer bindType);

    // ===== 登录设备管理 =====

    /** 获取登录设备列表 */
    List<LoginDevice> getDevices(Long userId);

    /** 记录新登录设备 */
    LoginDevice recordLogin(Long userId, String deviceName, String deviceInfo, String loginIp);

    /** 移除登录设备 */
    void removeDevice(Long userId, Long deviceId);

    // ===== 密码管理 =====

    /** 检查是否已设置密码 */
    boolean hasPassword(Long userId);

    /** 设置密码（首次） */
    void setPassword(Long userId, String newPassword);

    /** 修改密码（需旧密码验证） */
    void changePassword(Long userId, String oldPassword, String newPassword);

    // ===== 账号注销 =====

    /** 注销账号 */
    void deleteAccount(Long userId);

    // ===== 存储空间 =====

    /** 获取存储空间信息（上传文件大小、数量等） */
    Map<String, Object> getStorageInfo();

    /** 清理存储空间（type: cache/files/all） */
    Map<String, Object> clearStorage(String type);
}

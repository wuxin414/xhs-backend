package com.xhs.controller;

import com.xhs.common.Result;
import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.entity.BindAccount;
import com.xhs.entity.LoginDevice;
import com.xhs.entity.UserSetting;
import com.xhs.interceptor.LoginInterceptor;
import com.xhs.service.SettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/settings")
public class SettingsController {

    private final SettingsService settingsService;

    // ===== 通用设置 =====

    /** 获取用户设置 */
    @GetMapping
    public Result<UserSetting> getSettings(HttpServletRequest request) {
        Long userId = getUserId(request);
        return Result.success(settingsService.getSettings(userId));
    }

    /** 更新用户设置 */
    @PutMapping
    public Result<UserSetting> updateSettings(@RequestBody Map<String, Object> body,
                                             HttpServletRequest request) {
        Long userId = getUserId(request);
        Integer fontSize = body.containsKey("fontSize") ? ((Number) body.get("fontSize")).intValue() : null;
        Integer darkMode = body.containsKey("darkMode") ? ((Number) body.get("darkMode")).intValue() : null;
        Integer useSystemFont = body.containsKey("useSystemFont") ? ((Number) body.get("useSystemFont")).intValue() : null;
        Integer autoRefresh = body.containsKey("autoRefresh") ? ((Number) body.get("autoRefresh")).intValue() : null;
        return Result.success(settingsService.updateSettings(userId, fontSize, darkMode, useSystemFont, autoRefresh));
    }

    // ===== 第三方绑定 =====

    /** 获取绑定账号列表 */
    @GetMapping("/bind-accounts")
    public Result<List<BindAccount>> getBindAccounts(HttpServletRequest request) {
        Long userId = getUserId(request);
        List<BindAccount> accounts = settingsService.getBindAccounts(userId);
        // 添加各平台绑定状态（即使未绑定也返回状态信息）
        Map<Integer, String> typeNames = Map.of(1, "微信", 2, "微博", 3, "QQ");
        for (Map.Entry<Integer, String> entry : typeNames.entrySet()) {
            boolean bound = accounts.stream().anyMatch(a -> a.getBindType().equals(entry.getKey()));
            if (!bound) {
                BindAccount placeholder = new BindAccount();
                placeholder.setUserId(userId);
                placeholder.setBindType(entry.getKey());
                placeholder.setNickname(entry.getValue());
                accounts.add(placeholder);
            }
        }
        accounts.sort((a, b) -> a.getBindType().compareTo(b.getBindType()));
        return Result.success(accounts);
    }

    /** 绑定第三方账号 */
    @PostMapping("/bind-account")
    public Result<BindAccount> bindAccount(@RequestBody Map<String, String> body,
                                           HttpServletRequest request) {
        Long userId = getUserId(request);
        int bindType = Integer.parseInt(body.getOrDefault("bindType", "3"));
        String openId = body.getOrDefault("openId", "mock_openid_" + System.currentTimeMillis());
        String nickname = body.getOrDefault("nickname", "");
        String avatar = body.getOrDefault("avatar", "");
        return Result.success(settingsService.bindAccount(userId, bindType, openId, nickname, avatar));
    }

    /** 解绑第三方账号 */
    @DeleteMapping("/bind-account/{bindType}")
    public Result<Void> unbindAccount(@PathVariable Integer bindType,
                                      HttpServletRequest request) {
        Long userId = getUserId(request);
        settingsService.unbindAccount(userId, bindType);
        return Result.success();
    }

    // ===== 登录设备管理 =====

    /** 获取登录设备列表 */
    @GetMapping("/devices")
    public Result<List<LoginDevice>> getDevices(HttpServletRequest request) {
        Long userId = getUserId(request);
        return Result.success(settingsService.getDevices(userId));
    }

    /** 记录当前设备登录（模拟） */
    @PostMapping("/device")
    public Result<LoginDevice> recordDevice(@RequestBody(required = false) Map<String, String> body,
                                            HttpServletRequest request) {
        Long userId = getUserId(request);
        String deviceName = body != null && body.containsKey("deviceName") ? body.get("deviceName")
                : request.getHeader("User-Agent");
        if (deviceName != null && deviceName.length() > 100) deviceName = deviceName.substring(0, 100);
        String loginIp = request.getRemoteAddr();
        LoginDevice device = settingsService.recordLogin(userId, deviceName,
                body != null ? body.get("deviceInfo") : "", loginIp);
        return Result.success(device);
    }

    /** 移除登录设备 */
    @DeleteMapping("/device/{deviceId}")
    public Result<Void> removeDevice(@PathVariable Long deviceId,
                                     HttpServletRequest request) {
        Long userId = getUserId(request);
        settingsService.removeDevice(userId, deviceId);
        return Result.success();
    }

    // ===== 密码管理 =====

    /** 检查是否已设置密码 */
    @GetMapping("/password/status")
    public Result<Map<String, Boolean>> hasPassword(HttpServletRequest request) {
        Long userId = getUserId(request);
        boolean hasPassword = settingsService.hasPassword(userId);
        return Result.success(Map.of("hasPassword", hasPassword));
    }

    /** 首次设置密码 */
    @PostMapping("/password/set")
    public Result<Void> setPassword(@RequestBody Map<String, String> body,
                                     HttpServletRequest request) {
        Long userId = getUserId(request);
        String newPassword = body.get("newPassword");
        settingsService.setPassword(userId, newPassword);
        return Result.success();
    }

    /** 修改密码 */
    @PutMapping("/password/change")
    public Result<Void> changePassword(@RequestBody Map<String, String> body,
                                        HttpServletRequest request) {
        Long userId = getUserId(request);
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        settingsService.changePassword(userId, oldPassword, newPassword);
        return Result.success();
    }

    // ===== 存储空间 =====

    /** 获取存储空间信息 */
    @GetMapping("/storage")
    public Result<Map<String, Object>> getStorageInfo(HttpServletRequest request) {
        // 验证登录
        getUserId(request);
        return Result.success(settingsService.getStorageInfo());
    }

    /** 清理存储空间 */
    @PostMapping("/storage/clear")
    public Result<Map<String, Object>> clearStorage(@RequestBody Map<String, String> body,
                                                    HttpServletRequest request) {
        getUserId(request);
        String type = body.getOrDefault("type", "all");
        return Result.success(settingsService.clearStorage(type));
    }

    // ===== 账号注销 =====

    /** 注销账号 */
    @DeleteMapping("/account")
    public Result<Void> deleteAccount(HttpServletRequest request) {
        Long userId = getUserId(request);
        settingsService.deleteAccount(userId);
        return Result.success();
    }

    /**
     * 从 LoginInterceptor 的 ThreadLocal 获取当前登录用户ID
     * 请求已通过 LoginInterceptor 校验，ThreadLocal 中必然有值
     */
    private Long getUserId(HttpServletRequest request) {
        Long userId = LoginInterceptor.LOGIN_USER.get();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return userId;
    }
}

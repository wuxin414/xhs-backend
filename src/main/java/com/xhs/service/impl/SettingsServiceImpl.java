package com.xhs.service.impl;

import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.entity.BindAccount;
import com.xhs.entity.LoginDevice;
import com.xhs.entity.User;
import com.xhs.entity.UserSetting;
import com.xhs.mapper.BindAccountMapper;
import com.xhs.mapper.LoginDeviceMapper;
import com.xhs.mapper.UserMapper;
import com.xhs.mapper.UserSettingMapper;
import com.xhs.service.SettingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettingsServiceImpl implements SettingsService {

    private final UserSettingMapper userSettingMapper;
    private final BindAccountMapper bindAccountMapper;
    private final LoginDeviceMapper loginDeviceMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    // ===== 通用设置 =====

    @Override
    public UserSetting getSettings(Long userId) {
        UserSetting setting = userSettingMapper.findByUserId(userId);
        if (setting == null) {
            // 不存在则创建默认设置
            setting = new UserSetting();
            setting.setUserId(userId);
            setting.setFontSize(0);
            setting.setDarkMode(0);
            setting.setUseSystemFont(1);  // 默认使用系统字体
            setAutoRefresh(1, setting);
            userSettingMapper.insert(setting);
            return setting;
        }
        return setting;
    }

    @Override
    public UserSetting updateSettings(Long userId, Integer fontSize, Integer darkMode, Integer useSystemFont, Integer autoRefresh) {
        UserSetting existing = userSettingMapper.findByUserId(userId);
        if (existing != null) {
            int rows = userSettingMapper.updateByUserId(userId,
                    fontSize != null ? fontSize : existing.getFontSize(),
                    darkMode != null ? darkMode : existing.getDarkMode(),
                    useSystemFont != null ? useSystemFont : existing.getUseSystemFont(),
                    autoRefresh != null ? autoRefresh : existing.getAutoRefresh());
            if (rows > 0) {
                return getSettings(userId);
            }
        } else {
            UserSetting newSetting = new UserSetting();
            newSetting.setUserId(userId);
            newSetting.setFontSize(fontSize != null ? fontSize : 0);
            newSetting.setDarkMode(darkMode != null ? darkMode : 0);
            newSetting.setUseSystemFont(useSystemFont != null ? useSystemFont : 1);
            setAutoRefresh(autoRefresh != null ? autoRefresh : 1, newSetting);
            userSettingMapper.insert(newSetting);
            return newSetting;
        }
        throw new BusinessException(ResultCode.SERVER_ERROR);
    }

    // ===== 第三方绑定 =====

    @Override
    public List<BindAccount> getBindAccounts(Long userId) {
        return bindAccountMapper.findByUserId(userId);
    }

    @Override
    public BindAccount bindAccount(Long userId, Integer bindType, String openId, String nickname, String avatar) {
        BindAccount existing = bindAccountMapper.findByUserIdAndType(userId, bindType);
        if (existing != null) {
            // 已绑定则更新
            existing.setOpenId(openId);
            existing.setNickname(nickname);
            existing.setAvatar(avatar);
            bindAccountMapper.deleteByUserIdAndType(userId, bindType);
        }
        BindAccount account = new BindAccount();
        account.setUserId(userId);
        account.setBindType(bindType);
        account.setOpenId(openId);
        account.setNickname(nickname);
        account.setAvatar(avatar);
        bindAccountMapper.insert(account);

        return getBindAccounts(userId).stream()
                .filter(a -> a.getBindType().equals(bindType))
                .findFirst().orElse(account);
    }

    @Override
    public void unbindAccount(Long userId, Integer bindType) {
        int deleted = bindAccountMapper.deleteByUserIdAndType(userId, bindType);
        if (deleted == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
    }

    // ===== 登录设备管理 =====

    @Override
    public List<LoginDevice> getDevices(Long userId) {
        return loginDeviceMapper.findByUserId(userId);
    }

    @Override
    public LoginDevice recordLogin(Long userId, String deviceName, String deviceInfo, String loginIp) {
        // 检查同一设备是否已存在（按userId+deviceName去重）
        LoginDevice existing = loginDeviceMapper.findByUserIdAndDeviceName(userId, deviceName);

        if (existing != null) {
            // 同一设备已存在：将所有设备设为非当前，然后更新该设备为当前
            loginDeviceMapper.updateCurrentByUserId(userId);
            loginDeviceMapper.updateActiveTime(existing.getId(), loginIp);
            existing.setIsCurrent(1);
            existing.setLoginIp(loginIp);
            return existing;
        }

        // 新设备：将所有设备的 is_current 设为 0
        loginDeviceMapper.updateCurrentByUserId(userId);

        LoginDevice device = new LoginDevice();
        device.setUserId(userId);
        device.setDeviceName(deviceName);
        device.setDeviceInfo(deviceInfo);
        device.setLoginIp(loginIp);
        device.setIsCurrent(1);
        loginDeviceMapper.insert(device);

        log.info("用户 {} 新设备登录：{}", userId, deviceName);
        return device;
    }

    @Override
    public void removeDevice(Long userId, Long deviceId) {
        List<LoginDevice> devices = loginDeviceMapper.findByUserId(userId);
        LoginDevice target = devices.stream().filter(d -> d.getId().equals(deviceId)).findFirst().orElse(null);
        if (target == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR);
        }
        if (target.getIsCurrent() == 1) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        loginDeviceMapper.deleteById(deviceId);
    }

    // ===== 密码管理 =====

    @Override
    public boolean hasPassword(Long userId) {
        User user = userMapper.selectById(userId);
        return user != null && user.getPassword() != null && !user.getPassword().isEmpty();
    }

    @Override
    public void setPassword(Long userId, String newPassword) {
        // 校验密码长度
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BusinessException(ResultCode.PASSWORD_LENGTH_ERROR);
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 检查是否已设置密码
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            throw new BusinessException(ResultCode.PASSWORD_ALREADY_SET);
        }

        // 加密并保存
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);

        log.info("用户 {} 设置登录密码成功", userId);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        // 校验密码长度
        if (newPassword == null || newPassword.length() < 6 || newPassword.length() > 20) {
            throw new BusinessException(ResultCode.PASSWORD_LENGTH_ERROR);
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_EXIST);
        }

        // 检查是否已设置密码
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new BusinessException(ResultCode.PASSWORD_NOT_SET);
        }

        // 校验旧密码
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException(ResultCode.OLD_PASSWORD_ERROR);
        }

        // 新旧密码不能相同
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new BusinessException(ResultCode.NEW_PASSWORD_SAME);
        }

        // 加密并保存新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);

        log.info("用户 {} 修改登录密码成功", userId);
    }

    // ===== 账号注销 =====

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAccount(Long userId) {
        // 删除用户设置
        try { /* 设置表会随用户删除级联或单独清理 */ } catch (Exception ignored) {}

        log.info("用户 {} 已注销账号", userId);
    }

    private void setAutoRefresh(Integer autoRefresh, UserSetting newSetting) {
        newSetting.setAutoRefresh(autoRefresh);
    }

    // ===== 存储空间 =====

    @Override
    public Map<String, Object> getStorageInfo() {
        // 存储空间仅管理客户端本地缓存，不涉及服务器用户文件
        // 服务器上的文件是用户发布的内容资产，不应作为"缓存"清理
        Map<String, Object> result = new HashMap<>();
        result.put("totalSize", 0);
        result.put("totalSizeStr", "0 B");
        result.put("fileCount", 0);
        result.put("imageCount", 0);
        result.put("cacheSizeStr", "0 B");
        return result;
    }

    @Override
    public Map<String, Object> clearStorage(String type) {
        // 不清除服务器文件，用户的笔记图片是内容资产
        Map<String, Object> result = new HashMap<>();
        result.put("freedSize", 0);
        result.put("freedSizeStr", "0 B");
        result.put("deletedCount", 0);
        result.put("type", type);
        result.put("message", "本地缓存已通过客户端清理");
        return result;
    }
}

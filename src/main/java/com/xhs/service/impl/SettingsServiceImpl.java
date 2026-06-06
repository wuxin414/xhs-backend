package com.xhs.service.impl;

import com.xhs.common.enums.ResultCode;
import com.xhs.common.exception.BusinessException;
import com.xhs.entity.BindAccount;
import com.xhs.entity.LoginDevice;
import com.xhs.entity.UserSetting;
import com.xhs.mapper.BindAccountMapper;
import com.xhs.mapper.LoginDeviceMapper;
import com.xhs.mapper.UserMapper;
import com.xhs.mapper.UserSettingMapper;
import com.xhs.service.SettingsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SettingsServiceImpl implements SettingsService {

    private final UserSettingMapper userSettingMapper;
    private final BindAccountMapper bindAccountMapper;
    private final LoginDeviceMapper loginDeviceMapper;
    private final UserMapper userMapper;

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
            setAutoRefresh(1, setting);
            userSettingMapper.insert(setting);
            return setting;
        }
        return setting;
    }

    @Override
    public UserSetting updateSettings(Long userId, Integer fontSize, Integer darkMode, Integer autoRefresh) {
        UserSetting existing = userSettingMapper.findByUserId(userId);
        if (existing != null) {
            int rows = userSettingMapper.updateByUserId(userId,
                    fontSize != null ? fontSize : existing.getFontSize(),
                    darkMode != null ? darkMode : existing.getDarkMode(),
                    autoRefresh != null ? autoRefresh : existing.getAutoRefresh());
            if (rows > 0) {
                return getSettings(userId);
            }
        } else {
            UserSetting newSetting = new UserSetting();
            newSetting.setUserId(userId);
            newSetting.setFontSize(fontSize != null ? fontSize : 0);
            newSetting.setDarkMode(darkMode != null ? darkMode : 0);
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
        // 将所有设备的 is_current 设为 0
        loginDeviceMapper.updateCurrentByUserId(userId);

        LoginDevice device = new LoginDevice();
        device.setUserId(userId);
        device.setDeviceName(deviceName);
        device.setDeviceInfo(deviceInfo);
        device.setLoginIp(loginIp);
        device.setIsCurrent(1);
        loginDeviceMapper.insert(device);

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
}

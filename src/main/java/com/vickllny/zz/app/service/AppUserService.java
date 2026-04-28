package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.vickllny.zz.app.domain.AppUser;
import com.vickllny.zz.app.domain.enums.EnableStatus;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.dto.user.AppUserProfileResponse;
import com.vickllny.zz.app.exception.BizException;
import com.vickllny.zz.app.exception.ErrorCode;
import com.vickllny.zz.app.mapper.AppUserMapper;
import com.vickllny.zz.app.security.UserContextHolder;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 用户服务。
 */
@Service
@RequiredArgsConstructor
public class AppUserService {

    private final AppUserMapper appUserMapper;

    public AppUser findActiveByPhone(String phone) {
        AppUser user = appUserMapper.selectOne(new LambdaQueryWrapper<AppUser>()
            .eq(AppUser::getPhone, phone)
            .last("limit 1"));
        if (user == null) {
            return null;
        }
        if (YesNoStatus.YES.equals(user.getDeleted())) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        checkUserStatus(user);
        return user;
    }

    public AppUser getByIdRequired(Long userId) {
        AppUser user = appUserMapper.selectById(userId);
        if (user == null || YesNoStatus.YES.equals(user.getDeleted())) {
            throw new BizException(ErrorCode.USER_NOT_FOUND);
        }
        checkUserStatus(user);
        return user;
    }

    public AppUser createUser(String phone) {
        AppUser user = new AppUser();
        user.setPhone(phone);
        user.setNickname("用户");
        user.setStatus(EnableStatus.ENABLED);
        user.setDeleted(YesNoStatus.NO);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        appUserMapper.insert(user);
        return user;
    }

    public void updateLastLoginTime(Long userId) {
        AppUser user = new AppUser();
        user.setId(userId);
        user.setLastLoginTime(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        appUserMapper.updateById(user);
    }

    public AppUserProfileResponse getCurrentUserProfile() {
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new BizException(ErrorCode.UNAUTHORIZED);
        }
        return toProfile(getByIdRequired(userId));
    }

    public AppUserProfileResponse toProfile(AppUser user) {
        return AppUserProfileResponse.builder()
            .id(user.getId())
            .phone(user.getPhone())
            .nickname(user.getNickname())
            .avatarUrl(user.getAvatarUrl())
            .build();
    }

    private void checkUserStatus(AppUser user) {
        if (EnableStatus.DISABLED.equals(user.getStatus())) {
            throw new BizException(ErrorCode.USER_DISABLED);
        }
    }
}

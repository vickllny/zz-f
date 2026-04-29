package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.UserMembership;
import com.vickllny.zz.app.domain.enums.MembershipStatus;
import com.vickllny.zz.app.mapper.UserMembershipMapper;
import com.vickllny.zz.app.service.IUserMembershipService;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;

@Service
public class UserMembershipServiceImpl extends ServiceImpl<UserMembershipMapper, UserMembership> implements IUserMembershipService {

    @Override
    public UserMembership findCurrentActiveByUserId(Long userId, LocalDateTime now) {
        return getOne(new LambdaQueryWrapper<UserMembership>()
                .eq(UserMembership::getUserId, userId)
                .eq(UserMembership::getStatus, MembershipStatus.ACTIVE)
                .ge(UserMembership::getEndTime, now)
                .orderByDesc(UserMembership::getEndTime)
                .last("limit 1"), false);
    }
}

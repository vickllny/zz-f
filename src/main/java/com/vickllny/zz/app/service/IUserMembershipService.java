package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vickllny.zz.app.domain.UserMembership;
import java.time.LocalDateTime;

public interface IUserMembershipService extends IService<UserMembership> {

    UserMembership findCurrentActiveByUserId(Long userId, LocalDateTime now);
}

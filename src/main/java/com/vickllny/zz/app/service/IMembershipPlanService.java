package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vickllny.zz.app.domain.MembershipPlan;

public interface IMembershipPlanService extends IService<MembershipPlan> {

    MembershipPlan findByPlanId(Long planId);
}

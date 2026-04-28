package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.MembershipPlan;
import com.vickllny.zz.app.mapper.MembershipPlanMapper;
import com.vickllny.zz.app.service.IMembershipPlanService;
import org.springframework.stereotype.Service;

@Service
public class MembershipPlanServiceImpl extends ServiceImpl<MembershipPlanMapper, MembershipPlan> implements IMembershipPlanService {

    @Override
    public MembershipPlan findByPlanId(Long planId) {
        return getById(planId);
    }
}

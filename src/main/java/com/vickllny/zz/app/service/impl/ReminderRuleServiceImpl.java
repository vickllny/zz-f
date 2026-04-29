package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.ReminderRule;
import com.vickllny.zz.app.mapper.ReminderRuleMapper;
import com.vickllny.zz.app.service.IReminderRuleService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReminderRuleServiceImpl extends ServiceImpl<ReminderRuleMapper, ReminderRule> implements IReminderRuleService {

    @Override
    public List<ReminderRule> findByLicenseIdOrderByRemindDaysBeforeAsc(Long licenseId) {
        return list(new LambdaQueryWrapper<ReminderRule>()
                .eq(ReminderRule::getLicenseId, licenseId)
                .orderByAsc(ReminderRule::getRemindDaysBefore));
    }

    @Override
    public void removeByLicenseId(Long licenseId) {
        remove(new LambdaQueryWrapper<ReminderRule>()
                .eq(ReminderRule::getLicenseId, licenseId));
    }
}

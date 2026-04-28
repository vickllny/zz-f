package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.ReminderRule;
import com.vickllny.zz.app.mapper.ReminderRuleMapper;
import com.vickllny.zz.app.service.IReminderRuleService;
import org.springframework.stereotype.Service;

@Service
public class ReminderRuleServiceImpl extends ServiceImpl<ReminderRuleMapper, ReminderRule> implements IReminderRuleService {
}

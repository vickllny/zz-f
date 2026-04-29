package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vickllny.zz.app.domain.ReminderRule;
import java.util.List;

public interface IReminderRuleService extends IService<ReminderRule> {

    List<ReminderRule> findByLicenseIdOrderByRemindDaysBeforeAsc(Long licenseId);

    void removeByLicenseId(Long licenseId);
}

package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.ReminderTask;
import com.vickllny.zz.app.mapper.ReminderTaskMapper;
import com.vickllny.zz.app.service.IReminderTaskService;
import org.springframework.stereotype.Service;

@Service
public class ReminderTaskServiceImpl extends ServiceImpl<ReminderTaskMapper, ReminderTask> implements IReminderTaskService {

    @Override
    public void removeByLicenseId(Long licenseId) {
        remove(new LambdaQueryWrapper<ReminderTask>()
                .eq(ReminderTask::getLicenseId, licenseId));
    }
}

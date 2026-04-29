package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vickllny.zz.app.domain.ReminderTask;

public interface IReminderTaskService extends IService<ReminderTask> {

    void removeByLicenseId(Long licenseId);
}

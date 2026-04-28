package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vickllny.zz.app.domain.OcrTask;
import java.util.Set;

public interface IOcrTaskService extends IService<OcrTask> {

    long countByUserIdAndStatusSet(Long userId, Set<String> statuses);

    OcrTask findByTaskIdAndUserId(String taskId, Long userId);
}

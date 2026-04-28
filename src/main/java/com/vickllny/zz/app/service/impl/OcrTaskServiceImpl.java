package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.OcrTask;
import com.vickllny.zz.app.mapper.OcrTaskMapper;
import com.vickllny.zz.app.service.IOcrTaskService;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class OcrTaskServiceImpl extends ServiceImpl<OcrTaskMapper, OcrTask> implements IOcrTaskService {

    @Override
    public long countByUserIdAndStatusSet(Long userId, Set<String> statuses) {
        return count(new LambdaQueryWrapper<OcrTask>()
                .eq(OcrTask::getUserId, userId)
                .in(OcrTask::getStatus, statuses));
    }

    @Override
    public OcrTask findByTaskIdAndUserId(String taskId, Long userId) {
        return getOne(new LambdaQueryWrapper<OcrTask>()
                .eq(OcrTask::getTaskId, taskId)
                .eq(OcrTask::getUserId, userId)
                .last("limit 1"), false);
    }
}

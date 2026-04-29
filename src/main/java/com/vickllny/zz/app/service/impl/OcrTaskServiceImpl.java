package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.OcrTask;
import com.vickllny.zz.app.domain.enums.OcrTaskStatus;
import com.vickllny.zz.app.mapper.OcrTaskMapper;
import com.vickllny.zz.exception.BizException;
import com.vickllny.zz.exception.ErrorCode;
import com.vickllny.zz.app.service.IOcrTaskService;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class OcrTaskServiceImpl extends ServiceImpl<OcrTaskMapper, OcrTask> implements IOcrTaskService {

    @Override
    public long countByUserIdAndStatusSet(Long userId, Set<OcrTaskStatus> statuses) {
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

    @Override
    public List<OcrTask> findByTaskIdListAndUserId(List<String> taskIdList, Long userId) {
        return list(new LambdaQueryWrapper<OcrTask>()
                .in(OcrTask::getTaskId, taskIdList)
                .eq(OcrTask::getUserId, userId));
    }

    @Override
    public List<OcrTask> findByLicenseId(Long licenseId) {
        return list(new LambdaQueryWrapper<OcrTask>()
                .eq(OcrTask::getLicenseId, licenseId));
    }

    @Override
    public void updateStatusWithCheck(OcrTask task, OcrTaskStatus targetStatus) {
        OcrTaskStatus currentStatus = task.getStatus();
        if (currentStatus != null && !currentStatus.canTransitionTo(targetStatus)) {
            throw new BizException(ErrorCode.LICENSE_OCR_TASK_INVALID_STATUS,
                    "OCR任务状态不允许从 " + currentStatus.name() + " 迁移到 " + targetStatus.name());
        }
        task.setStatus(targetStatus);
        updateById(task);
    }
}

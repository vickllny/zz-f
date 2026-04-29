package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vickllny.zz.app.domain.OcrTask;
import com.vickllny.zz.app.domain.enums.OcrTaskStatus;
import java.util.List;
import java.util.Set;

public interface IOcrTaskService extends IService<OcrTask> {

    long countByUserIdAndStatusSet(Long userId, Set<OcrTaskStatus> statuses);

    OcrTask findByTaskIdAndUserId(String taskId, Long userId);

    List<OcrTask> findByTaskIdListAndUserId(List<String> taskIdList, Long userId);

    List<OcrTask> findByLicenseId(Long licenseId);

    void updateStatusWithCheck(OcrTask task, OcrTaskStatus targetStatus);
}

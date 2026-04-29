package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vickllny.zz.app.domain.FileResource;
import java.time.LocalDateTime;
import java.util.List;

public interface IFileResourceService extends IService<FileResource> {

    FileResource findByUserIdAndFileKey(Long userId, String fileKey);

    FileResource findReusableByUserIdAndFileHash(Long userId, String fileHash);

    long countTempResourcesByUserId(Long userId);

    FileResource findByIdAndUserId(Long id, Long userId);

    List<FileResource> findByIdListAndUserId(List<Long> idList, Long userId);

    List<FileResource> findByIdList(List<Long> idList);

    List<FileResource> findExpiredTempResourcesBefore(LocalDateTime deadline, int limit);
}

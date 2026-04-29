package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.FileResource;
import com.vickllny.zz.app.mapper.FileResourceMapper;
import com.vickllny.zz.app.service.IFileResourceService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class FileResourceServiceImpl extends ServiceImpl<FileResourceMapper, FileResource> implements IFileResourceService {

    @Override
    public FileResource findByUserIdAndFileKey(Long userId, String fileKey) {
        return getOne(new LambdaQueryWrapper<FileResource>()
                .eq(FileResource::getUserId, userId)
                .eq(FileResource::getFileKey, fileKey)
                .last("limit 1"), false);
    }

    @Override
    public FileResource findReusableByUserIdAndFileHash(Long userId, String fileHash) {
        return getOne(new LambdaQueryWrapper<FileResource>()
                .eq(FileResource::getUserId, userId)
                .eq(FileResource::getFileHash, fileHash)
                .in(FileResource::getStatus, List.of("TEMP", "USED"))
                .orderByDesc(FileResource::getId)
                .last("limit 1"), false);
    }

    @Override
    public long countTempResourcesByUserId(Long userId) {
        return count(new LambdaQueryWrapper<FileResource>()
                .eq(FileResource::getUserId, userId)
                .eq(FileResource::getStatus, "TEMP"));
    }

    @Override
    public FileResource findByIdAndUserId(Long id, Long userId) {
        return getOne(new LambdaQueryWrapper<FileResource>()
                .eq(FileResource::getId, id)
                .eq(FileResource::getUserId, userId)
                .last("limit 1"), false);
    }

    @Override
    public List<FileResource> findByIdListAndUserId(List<Long> idList, Long userId) {
        return list(new LambdaQueryWrapper<FileResource>()
                .in(FileResource::getId, idList)
                .eq(FileResource::getUserId, userId));
    }

    @Override
    public List<FileResource> findByIdList(List<Long> idList) {
        return listByIds(idList);
    }

    @Override
    public List<FileResource> findExpiredTempResourcesBefore(LocalDateTime deadline, int limit) {
        return list(new LambdaQueryWrapper<FileResource>()
                .eq(FileResource::getStatus, "TEMP")
                .lt(FileResource::getCreatedAt, deadline)
                .orderByAsc(FileResource::getId)
                .last("limit " + limit));
    }
}

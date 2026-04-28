package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.OcrResultCache;
import com.vickllny.zz.app.mapper.OcrResultCacheMapper;
import com.vickllny.zz.app.service.IOcrResultCacheService;
import org.springframework.stereotype.Service;

@Service
public class OcrResultCacheServiceImpl extends ServiceImpl<OcrResultCacheMapper, OcrResultCache> implements IOcrResultCacheService {

    @Override
    public OcrResultCache findByFileHash(String fileHash) {
        return getOne(new LambdaQueryWrapper<OcrResultCache>()
                .eq(OcrResultCache::getFileHash, fileHash)
                .last("limit 1"), false);
    }
}

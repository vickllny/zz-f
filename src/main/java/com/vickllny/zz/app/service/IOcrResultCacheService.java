package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vickllny.zz.app.domain.OcrResultCache;

public interface IOcrResultCacheService extends IService<OcrResultCache> {

    OcrResultCache findByFileHash(String fileHash);
}

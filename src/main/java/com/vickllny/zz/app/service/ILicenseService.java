package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vickllny.zz.app.domain.License;
import java.util.List;

public interface ILicenseService extends IService<License> {

    License findByIdAndUserId(Long id, Long userId);

    License findByIdAndUserIdAndDeleted(Long id, Long userId);

    long countByUserIdAndKeywordAndLicenseTypeId(Long userId, String keyword, Long licenseTypeId);

    List<License> findPageByUserIdAndKeywordAndLicenseTypeIdOrderByExpireDate(Long userId, String keyword, Long licenseTypeId, long offset, long size);
}

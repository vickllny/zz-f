package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.License;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.mapper.LicenseMapper;
import com.vickllny.zz.app.service.ILicenseService;
import java.util.List;
import org.springframework.util.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class LicenseServiceImpl extends ServiceImpl<LicenseMapper, License> implements ILicenseService {

    @Override
    public License findByIdAndUserId(Long id, Long userId) {
        return getOne(new LambdaQueryWrapper<License>()
                .eq(License::getId, id)
                .eq(License::getUserId, userId)
                .last("limit 1"), false);
    }

    @Override
    public License findByIdAndUserIdAndDeleted(Long id, Long userId) {
        return getOne(new LambdaQueryWrapper<License>()
                .eq(License::getId, id)
                .eq(License::getUserId, userId)
                .eq(License::getDeleted, YesNoStatus.NO)
                .last("limit 1"), false);
    }

    @Override
    public long countByUserIdAndKeywordAndLicenseTypeId(Long userId, String keyword, Long licenseTypeId) {
        return count(buildLicenseQuery(userId, keyword, licenseTypeId));
    }

    @Override
    public List<License> findPageByUserIdAndKeywordAndLicenseTypeIdOrderByExpireDate(Long userId, String keyword, Long licenseTypeId, long offset, long size) {
        return list(buildLicenseQuery(userId, keyword, licenseTypeId)
                .last("order by expire_date is null asc, expire_date asc, id desc limit " + offset + "," + size));
    }

    private LambdaQueryWrapper<License> buildLicenseQuery(Long userId, String keyword, Long licenseTypeId) {
        return new LambdaQueryWrapper<License>()
                .eq(License::getUserId, userId)
                .eq(License::getDeleted, YesNoStatus.NO)
                .eq(licenseTypeId != null, License::getLicenseTypeId, licenseTypeId)
                .and(StringUtils.hasText(keyword), wrapper -> wrapper
                        .like(License::getLicenseName, keyword)
                        .or()
                        .like(License::getLicenseNo, keyword));
    }
}

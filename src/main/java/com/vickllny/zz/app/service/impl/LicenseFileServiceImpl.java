package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.LicenseFile;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import com.vickllny.zz.app.mapper.LicenseFileMapper;
import com.vickllny.zz.app.service.ILicenseFileService;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class LicenseFileServiceImpl extends ServiceImpl<LicenseFileMapper, LicenseFile> implements ILicenseFileService {

    @Override
    public long countByFileResourceIdAndDeleted(Long fileResourceId, YesNoStatus deleted) {
        return count(new LambdaQueryWrapper<LicenseFile>()
                .eq(LicenseFile::getFileResourceId, fileResourceId)
                .eq(LicenseFile::getDeleted, deleted));
    }

    @Override
    public List<LicenseFile> findByLicenseIdListAndIsCoverAndDeleted(List<Long> licenseIdList, YesNoStatus isCover, YesNoStatus deleted) {
        return list(new LambdaQueryWrapper<LicenseFile>()
                .in(LicenseFile::getLicenseId, licenseIdList)
                .eq(LicenseFile::getIsCover, isCover)
                .eq(LicenseFile::getDeleted, deleted)
                .orderByDesc(LicenseFile::getId));
    }

    @Override
    public List<LicenseFile> findByLicenseIdAndDeletedOrderByIdAsc(Long licenseId, YesNoStatus deleted) {
        return list(new LambdaQueryWrapper<LicenseFile>()
                .eq(LicenseFile::getLicenseId, licenseId)
                .eq(LicenseFile::getDeleted, deleted)
                .orderByAsc(LicenseFile::getId));
    }

    @Override
    public void markDeletedByLicenseId(Long licenseId, YesNoStatus deleted) {
        LicenseFile updating = new LicenseFile();
        updating.setDeleted(deleted);
        update(updating, new LambdaQueryWrapper<LicenseFile>()
                .eq(LicenseFile::getLicenseId, licenseId)
                .eq(LicenseFile::getDeleted, YesNoStatus.NO));
    }
}

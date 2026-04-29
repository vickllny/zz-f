package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vickllny.zz.app.domain.LicenseFile;
import com.vickllny.zz.app.domain.enums.YesNoStatus;
import java.util.List;

public interface ILicenseFileService extends IService<LicenseFile> {

    long countByFileResourceIdAndDeleted(Long fileResourceId, YesNoStatus deleted);

    List<LicenseFile> findByLicenseIdListAndIsCoverAndDeleted(List<Long> licenseIdList, YesNoStatus isCover, YesNoStatus deleted);

    List<LicenseFile> findByLicenseIdAndDeletedOrderByIdAsc(Long licenseId, YesNoStatus deleted);

    void markDeletedByLicenseId(Long licenseId, YesNoStatus deleted);
}

package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.LicenseOcrRecord;
import com.vickllny.zz.app.mapper.LicenseOcrRecordMapper;
import com.vickllny.zz.app.service.ILicenseOcrRecordService;
import org.springframework.stereotype.Service;

@Service
public class LicenseOcrRecordServiceImpl extends ServiceImpl<LicenseOcrRecordMapper, LicenseOcrRecord> implements ILicenseOcrRecordService {
}

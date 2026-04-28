package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.AiUsageRecord;
import com.vickllny.zz.app.mapper.AiUsageRecordMapper;
import com.vickllny.zz.app.service.IAiUsageRecordService;
import org.springframework.stereotype.Service;

@Service
public class AiUsageRecordServiceImpl extends ServiceImpl<AiUsageRecordMapper, AiUsageRecord> implements IAiUsageRecordService {
}

package org.aihom.modules.approval.service.impl;

import org.aihom.modules.approval.entity.AppRecord;
import org.aihom.modules.approval.mapper.AppRecordMapper;
import org.aihom.modules.approval.service.IAppRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.List;

/**
 * 审批流转记录 Service 实现
 *
 * @author AIHOM
 */
@Service
public class AppRecordServiceImpl extends ServiceImpl<AppRecordMapper, AppRecord> implements IAppRecordService {

    @Autowired
    private AppRecordMapper appRecordMapper;

    @Override
    public List<AppRecord> selectByMainId(String mainId) {
        return appRecordMapper.selectByMainId(mainId);
    }
}

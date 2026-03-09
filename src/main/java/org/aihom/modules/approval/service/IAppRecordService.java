package org.aihom.modules.approval.service;

import org.aihom.modules.approval.entity.AppRecord;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 审批流转记录 Service 接口
 *
 * @author AIHOM
 */
public interface IAppRecordService extends IService<AppRecord> {

    /**
     * 通过主表ID查询子表数据
     *
     * @param mainId 主表ID
     * @return 审批流转记录列表
     */
    List<AppRecord> selectByMainId(String mainId);
}

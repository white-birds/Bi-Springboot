package org.aihom.modules.approval.service;

import org.aihom.modules.approval.entity.AppRecord;
import org.aihom.modules.approval.entity.AppProject;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/**
 * 审批主表 Service 接口
 *
 * @author AIHOM
 */
public interface IAppProjectService extends IService<AppProject> {

    /**
     * 添加审批主表及子表数据
     *
     * @param appProject    审批主表
     * @param appRecordList 审批流转记录列表
     */
    void saveMain(AppProject appProject, List<AppRecord> appRecordList);

    /**
     * 修改审批主表及子表数据
     *
     * @param appProject    审批主表
     * @param appRecordList 审批流转记录列表
     */
    void updateMain(AppProject appProject, List<AppRecord> appRecordList);

    /**
     * 删除审批主表及子表数据
     *
     * @param id 主表ID
     */
    void delMain(String id);

    /**
     * 批量删除审批主表及子表数据
     *
     * @param idList 主表ID列表
     */
    void delBatchMain(Collection<? extends Serializable> idList);
}

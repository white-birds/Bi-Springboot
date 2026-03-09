package org.aihom.modules.approval.mapper;

import org.apache.ibatis.annotations.Param;
import org.aihom.modules.approval.entity.AppRecord;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * 审批流转记录 Mapper
 *
 * @author AIHOM
 */
public interface AppRecordMapper extends BaseMapper<AppRecord> {

    /**
     * 通过主表id删除子表数据
     *
     * @param mainId 主表id
     * @return boolean
     */
    boolean deleteByMainId(@Param("mainId") String mainId);

    /**
     * 通过主表id查询子表数据
     *
     * @param mainId 主表id
     * @return List<AppRecord>
     */
    List<AppRecord> selectByMainId(@Param("mainId") String mainId);
}

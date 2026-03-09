package org.aihom.modules.superset.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * Superset 元数据 Mapper
 *
 * @author AIHOM
 */
@Mapper
public interface SupersetMetadataMapper {

    /**
     * 查询嵌入式仪表板列表
     */
    @Select("SELECT dashboard_title AS name, uuid AS rawUuid FROM dashboards WHERE published = 1")
    List<Map<String, Object>> selectEmbeddedDashboards();
}

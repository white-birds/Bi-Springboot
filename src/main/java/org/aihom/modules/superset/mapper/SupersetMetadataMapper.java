package org.aihom.modules.superset.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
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
@DS("superset")
public interface SupersetMetadataMapper {

    /**
     * 查询嵌入式仪表板列表（只返回配置了嵌入式的仪表板）
     */
    @Select("SELECT d.dashboard_title AS name, lower(hex(ed.uuid)) AS rawUuid " +
            "FROM dashboards d " +
            "JOIN embedded_dashboards ed ON d.id = ed.dashboard_id " +
            "WHERE d.published = 1")
    List<Map<String, Object>> selectEmbeddedDashboards();
}

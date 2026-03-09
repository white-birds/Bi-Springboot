package org.aihom.modules.superset.service;

import java.util.List;
import java.util.Map;

/**
 * Superset Service 接口
 *
 * @author AIHOM
 */
public interface ISupersetService {

    /**
     * 获取仪表板列表
     *
     * @return 仪表板列表
     */
    List<Map<String, String>> getDashboardList();

    /**
     * 获取 Guest Token（嵌入式仪表板）
     *
     * @param embeddedDashboardUuid 嵌入式仪表板 UUID
     * @return Guest Token
     */
    String getGuestTokenForEmbeddedDashboard(String embeddedDashboardUuid);

    /**
     * 获取 Guest Token（普通仪表板）
     *
     * @param dashboardId 仪表板 ID
     * @return Guest Token
     */
    String getGuestTokenForDashboard(String dashboardId);

    /**
     * 获取配置信息
     *
     * @return 配置信息
     */
    Map<String, String> getConfig();
}

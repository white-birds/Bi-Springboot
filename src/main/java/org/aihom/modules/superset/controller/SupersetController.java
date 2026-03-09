package org.aihom.modules.superset.controller;

import org.aihom.modules.superset.service.ISupersetService;
import org.aihom.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Superset Controller
 *
 * @author AIHOM
 */
@RestController
@RequestMapping("/superset")
public class SupersetController {

    @Autowired
    private ISupersetService supersetService;

    @GetMapping("/config")
    public Result<Map<String, String>> getConfig() {
        return Result.ok(supersetService.getConfig());
    }

    @GetMapping("/system-token")
    public Result<String> getSystemToken(
            @RequestParam(name = "dashboardId", required = false) String dashboardId,
            @RequestParam(name = "embeddedUuid", required = false) String embeddedUuid
    ) {
        if (embeddedUuid != null && !embeddedUuid.trim().isEmpty()) {
            return Result.ok(supersetService.getGuestTokenForEmbeddedDashboard(embeddedUuid));
        }
        if (dashboardId == null || dashboardId.trim().isEmpty()) {
            return Result.error("dashboardId 或 embeddedUuid 不能为空");
        }
        return Result.ok(supersetService.getGuestTokenForDashboard(dashboardId));
    }

    @GetMapping("/dashboards")
    public Result<List<Map<String, String>>> getDashboards() {
        List<Map<String, String>> list = supersetService.getDashboardList();
        return Result.ok(list);
    }
}

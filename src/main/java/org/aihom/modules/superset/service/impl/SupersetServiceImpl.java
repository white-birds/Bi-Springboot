package org.aihom.modules.superset.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Cookie;
import okhttp3.CookieJar;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.aihom.modules.superset.mapper.SupersetMetadataMapper;
import org.aihom.modules.superset.service.ISupersetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class SupersetServiceImpl implements ISupersetService {

    @Autowired
    private SupersetMetadataMapper metadataMapper;

    @Value("${superset.url:http://localhost:8088}")
    private String supersetUrl;

    @Value("${superset.auth.username:admin}")
    private String supersetUsername;

    @Value("${superset.auth.password:admin}")
    private String supersetPassword;

    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    private static final CookieJar cookieJar = new CookieJar() {
        private final Map<String, List<Cookie>> store = new ConcurrentHashMap<>();

        @Override
        public void saveFromResponse(HttpUrl url, List<Cookie> cookies) {
            store.put(url.host(), cookies);
        }

        @Override
        public List<Cookie> loadForRequest(HttpUrl url) {
            return store.getOrDefault(url.host(), new ArrayList<>());
        }
    };

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .cookieJar(cookieJar)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    @Override
    public List<Map<String, String>> getDashboardList() {
        log.info("开始查询 Superset 仪表板列表...");
        List<Map<String, Object>> rawData = metadataMapper.selectEmbeddedDashboards();
        log.info("从数据库查询到 {} 条记录", rawData.size());

        List<Map<String, String>> result = new ArrayList<>();

        for (Map<String, Object> map : rawData) {
            Map<String, String> dashboard = new HashMap<>();
            dashboard.put("name", (String) map.get("name"));
            
            // 处理 UUID：可能是 byte[] 或 String
            Object rawUuidObj = map.get("rawUuid");
            String rawUuid;
            if (rawUuidObj instanceof byte[]) {
                // 如果是字节数组，转换为十六进制字符串
                rawUuid = bytesToHex((byte[]) rawUuidObj);
            } else {
                // 如果已经是字符串，直接使用
                rawUuid = (String) rawUuidObj;
            }
            
            dashboard.put("uuid", formatUuid(rawUuid));
            result.add(dashboard);
        }

        log.info("最终返回 {} 个仪表板", result.size());
        return result;
    }
    
    /**
     * 将字节数组转换为十六进制字符串
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private String formatUuid(String hex) {
        if (hex == null || hex.length() != 32) return hex;
        return hex.replaceFirst(
                "(\\p{XDigit}{8})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}+)",
                "$1-$2-$3-$4-$5"
        );
    }

    @Override
    public String getGuestTokenForEmbeddedDashboard(String embeddedDashboardUuid) {
        log.info("========== 开始获取 Embedded Dashboard Guest Token ==========");

        if (embeddedDashboardUuid == null || embeddedDashboardUuid.trim().isEmpty()) {
            throw new IllegalArgumentException("embeddedDashboardUuid 不能为空");
        }

        String accessToken = loginAndGetAccessToken();
        String csrfToken = getCsrfToken(accessToken);
        String url = supersetUrl + "/api/v1/security/guest_token/";

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("resources", List.of(
                Map.of("type", "dashboard", "id", embeddedDashboardUuid)
        ));
        requestBody.put("rls", List.of());
        requestBody.put("roles", List.of("Public"));
        requestBody.put("user", Map.of(
                "username", "guest_user",
                "first_name", "Guest",
                "last_name", "User",
                "locale", "zh"
        ));

        RequestBody body = RequestBody.create(JSON.toJSONString(requestBody), JSON_MEDIA_TYPE);

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Authorization", "Bearer " + accessToken)
                .addHeader("X-CSRFToken", csrfToken)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "无响应体";
                log.error("Superset guest_token(embedded) 请求失败: {}", errorBody);
                throw new RuntimeException("Superset API 调用失败: " + response.code());
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            JSONObject jsonResponse = JSON.parseObject(responseBody);
            String token = jsonResponse.getString("token");

            log.info("========== Guest Token 获取完成 ==========");
            return token;
        } catch (IOException e) {
            log.error("Superset guest_token(embedded) 网络请求失败: {}", e.getMessage());
            throw new RuntimeException("获取系统访问令牌失败: " + e.getMessage());
        }
    }

    @Override
    public String getGuestTokenForDashboard(String dashboardId) {
        if (dashboardId == null || dashboardId.trim().isEmpty()) {
            throw new IllegalArgumentException("dashboardId 不能为空");
        }

        String accessToken = loginAndGetAccessToken();
        String csrfToken = getCsrfToken(accessToken);
        String url = supersetUrl + "/api/v1/security/guest_token/";

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("resources", List.of(
                Map.of("type", "dashboard", "id", dashboardId)
        ));
        requestBody.put("rls", List.of());
        requestBody.put("roles", List.of("Public"));
        requestBody.put("user", Map.of(
                "username", "guest",
                "first_name", "Guest",
                "last_name", "User",
                "locale", "zh"
        ));

        RequestBody body = RequestBody.create(JSON.toJSONString(requestBody), JSON_MEDIA_TYPE);

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Authorization", "Bearer " + accessToken)
                .addHeader("X-CSRFToken", csrfToken)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "无响应体";
                log.error("Superset guest_token 请求失败: {}", errorBody);
                throw new RuntimeException("Superset API 调用失败: " + response.code());
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            JSONObject jsonResponse = JSON.parseObject(responseBody);
            return jsonResponse.getString("token");
        } catch (IOException e) {
            log.error("Superset guest_token 网络请求失败: {}", e.getMessage());
            throw new RuntimeException("获取系统访问令牌失败: " + e.getMessage());
        }
    }

    private String loginAndGetAccessToken() {
        String url = supersetUrl + "/api/v1/security/login";

        Map<String, Object> loginBody = new HashMap<>();
        loginBody.put("username", supersetUsername);
        loginBody.put("password", supersetPassword);
        loginBody.put("provider", "db");
        loginBody.put("refresh", true);

        RequestBody body = RequestBody.create(JSON.toJSONString(loginBody), JSON_MEDIA_TYPE);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Superset login 失败: " + response.code());
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            JSONObject json = JSON.parseObject(responseBody);
            return json.getString("access_token");
        } catch (IOException e) {
            log.error("Superset login 网络请求失败: {}", e.getMessage());
            throw new RuntimeException("Superset login 网络请求失败: " + e.getMessage());
        }
    }

    private String getCsrfToken(String accessToken) {
        String url = supersetUrl + "/api/v1/security/csrf_token/";

        Request request = new Request.Builder()
                .url(url)
                .get()
                .addHeader("Authorization", "Bearer " + accessToken)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new RuntimeException("Superset csrf_token 获取失败: " + response.code());
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            JSONObject json = JSON.parseObject(responseBody);
            return json.getString("result");
        } catch (IOException e) {
            log.error("Superset csrf_token 网络请求失败: {}", e.getMessage());
            throw new RuntimeException("Superset csrf_token 网络请求失败: " + e.getMessage());
        }
    }

    @Override
    public Map<String, String> getConfig() {
        Map<String, String> config = new HashMap<>();
        config.put("supersetUrl", supersetUrl);
        return config;
    }
}

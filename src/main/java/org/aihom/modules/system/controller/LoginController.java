package org.aihom.modules.system.controller;

import com.alibaba.fastjson2.JSONObject;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.aihom.common.Result;
import org.aihom.modules.system.entity.SysUser;
import org.aihom.modules.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.UUID;

/**
 * 用户登录与注册控制器 (采用 JWT 单点登录)
 *
 * @author AIHOM
 */
@RestController
@RequestMapping("/sys")
@Tag(name = "用户登录")
@Slf4j
public class LoginController {

    // JWT 秘钥
    private static final String SSO_SECRET = "aihom_approval_secret_key_2026";
    
    @Autowired
    private ISysUserService sysUserService;

    /**
     * 生成 JWT Token
     */
    private String generateSsoToken(String username, String realname) {
        Algorithm algorithm = Algorithm.HMAC256(SSO_SECRET);
        return JWT.create()
                .withClaim("username", username)
                .withClaim("realname", realname)
                .withExpiresAt(new Date(System.currentTimeMillis() + 24 * 3600 * 1000))
                .sign(algorithm);
    }

    @Operation(summary = "登录接口")
    @PostMapping("/login")
    public Result<JSONObject> login(@RequestBody JSONObject loginModel) {
        String username = loginModel.getString("username");
        String password = loginModel.getString("password");

        log.info("用户登录: username={}", username);

        // 从数据库查询用户
        SysUser user = sysUserService.getUserByUsername(username);
        
        if (user == null) {
            log.warn("用户不存在: username={}", username);
            return Result.error("用户名或密码错误");
        }
        
        // 验证密码
        if (!sysUserService.verifyPassword(password, user.getPassword())) {
            log.warn("密码错误: username={}", username);
            return Result.error("用户名或密码错误");
        }

        JSONObject userInfo = new JSONObject();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realname", user.getRealname());
        userInfo.put("avatar", user.getAvatar() != null ? user.getAvatar() : "");

        JSONObject data = new JSONObject();
        data.put("token", generateSsoToken(user.getUsername(), user.getRealname()));
        data.put("userInfo", userInfo);

        log.info("用户登录成功: username={}", username);
        return Result.ok("登录成功", data);
    }

    @Operation(summary = "注册接口")
    @PostMapping("/register")
    public Result<JSONObject> register(@RequestBody JSONObject registerModel) {
        String username = registerModel.getString("username");
        String password = registerModel.getString("password");
        String realname = registerModel.getString("realname");

        // TODO: 这里执行数据库的 INSERT 插入用户操作

        JSONObject userInfo = new JSONObject();
        userInfo.put("id", UUID.randomUUID().toString());
        userInfo.put("username", username);
        userInfo.put("realname", realname == null ? username : realname);

        JSONObject data = new JSONObject();
        data.put("token", generateSsoToken(username, userInfo.getString("realname")));
        data.put("userInfo", userInfo);

        return Result.ok("注册并登录成功", data);
    }

    @Operation(summary = "退出登录")
    @PostMapping("/logout")
    public Result<Object> logout() {
        return Result.ok("退出成功");
    }

    @Operation(summary = "获取用户信息")
    @GetMapping("/user/getUserInfo")
    public Result<JSONObject> getUserInfo() {
        JSONObject userInfo = new JSONObject();
        userInfo.put("id", "1");
        userInfo.put("username", "admin");
        userInfo.put("realname", "管理员");
        userInfo.put("avatar", "");
        return Result.ok(userInfo);
    }
}

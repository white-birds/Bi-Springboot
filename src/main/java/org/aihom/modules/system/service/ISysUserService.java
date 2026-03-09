package org.aihom.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.aihom.modules.system.entity.SysUser;

/**
 * 系统用户服务接口
 */
public interface ISysUserService extends IService<SysUser> {
    
    /**
     * 根据用户名查询用户
     */
    SysUser getUserByUsername(String username);
    
    /**
     * 验证密码
     */
    boolean verifyPassword(String rawPassword, String encodedPassword);
}

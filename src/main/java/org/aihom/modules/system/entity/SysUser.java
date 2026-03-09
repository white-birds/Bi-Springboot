package org.aihom.modules.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 系统用户实体
 */
@Data
@TableName("sys_user")
public class SysUser implements Serializable {
    
    @TableId
    private String id;
    
    private String username;
    
    private String password;
    
    private String realname;
    
    private String email;
    
    private String phone;
    
    private String avatar;
    
    private Integer status;
    
    private Integer delFlag;
    
    private Date createTime;
    
    private Date updateTime;
}

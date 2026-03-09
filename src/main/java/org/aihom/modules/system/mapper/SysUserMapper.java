package org.aihom.modules.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.aihom.modules.system.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统用户 Mapper
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
}

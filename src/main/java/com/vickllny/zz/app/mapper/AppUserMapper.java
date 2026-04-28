package com.vickllny.zz.app.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.vickllny.zz.app.domain.AppUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper。
 */
@Mapper
public interface AppUserMapper extends BaseMapper<AppUser> {

}

package com.restaurant.modules.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.restaurant.modules.system.dto.LoginRequest;
import com.restaurant.modules.system.dto.LoginResponse;
import com.restaurant.modules.system.entity.SysUser;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface SysUserService extends IService<SysUser>, UserDetailsService {

    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);

    /**
     * 根据用户名查询用户
     */
    SysUser getByUsername(String username);
}

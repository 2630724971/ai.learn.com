package com.restaurant.modules.system.controller;

import com.restaurant.common.result.R;
import com.restaurant.modules.system.dto.LoginRequest;
import com.restaurant.modules.system.dto.LoginResponse;
import com.restaurant.modules.system.service.SysUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService sysUserService;

    @PostMapping("/login")
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = sysUserService.login(request);
        return R.ok("登录成功", response);
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        return R.ok("退出成功");
    }
}

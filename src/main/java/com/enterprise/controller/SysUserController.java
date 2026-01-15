package com.enterprise.controller;

import com.enterprise.common.result.Result;
import com.enterprise.dto.SysUserCreateDTO;
import com.enterprise.entity.SysUser;
import com.enterprise.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.enterprise.dto.SysUserLoginDTO;
import com.enterprise.security.JwtUtil;
import com.enterprise.vo.SysUserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "用户管理", description = "用户相关接口")
@RestController
@RequestMapping("/user")
public class SysUserController {

    private final SysUserService sysUserService;

    public SysUserController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @PostMapping("/create2")
    public Result<Long> create(@Valid @RequestBody SysUserCreateDTO dto) {
        // 判断用户名是否存在
        boolean exists = sysUserService.lambdaQuery()
                .eq(SysUser::getUsername, dto.getUsername())
                .count()>0;

        if (exists) {
            return Result.fail("用户名已存在");
        }
        // 创建用户
        SysUser user = new SysUser();
        BeanUtils.copyProperties(dto, user);
        // 密码加密
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        user.setPassword(encoder.encode(dto.getPassword()));
        // status 默认值
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        // 保存用户
        sysUserService.save(user);
        // 返回用户ID
        return Result.success(user.getId());
    }

    @Operation(summary = "根据ID查询用户")
    @GetMapping("/{id}")
    public Result<SysUser> get(@PathVariable Long id) {
        return Result.success(sysUserService.getById(id));
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<Object> login(@Valid @RequestBody SysUserLoginDTO dto) {

        // 1️⃣ 根据用户名查用户
        SysUser user = sysUserService.lambdaQuery()
                .eq(SysUser::getUsername, dto.getUsername())
                .one();

        // 2️⃣ 用户不存在
        if (user == null) {
            return Result.fail("用户名或密码错误");
        }

        // 3️⃣ 校验密码（BCrypt）
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        if (!encoder.matches(dto.getPassword(), user.getPassword())) {
            return Result.fail("用户名或密码错误");
        }

        // 4️⃣ 生成 JWT
        String token = JwtUtil.generateToken(user.getId(), user.getUsername());

        // 5️⃣ 组装返回 VO（不包含 password）
        SysUserVO vo = new SysUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());

        return Result.success(
                Map.of(
                        "token", token,
                        "user", vo
                )
        );
    }
    @GetMapping("/me")
    public Result<Map<String, Object>> me(HttpServletRequest request) {
        Object userId = request.getAttribute("userId");
        Object username = request.getAttribute("username");
        Map<String, Object> data = new HashMap<>();
        data.put("userId", userId);
        data.put("username", username);
        return Result.success(data);
    }


}

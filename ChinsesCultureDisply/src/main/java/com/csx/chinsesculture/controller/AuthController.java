package com.csx.chinsesculture.controller;

import com.csx.chinsesculture.entity.User;
import com.csx.chinsesculture.interceptor.AuthInterceptor;
import com.csx.chinsesculture.service.UserService;
import com.csx.chinsesculture.utils.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> request) {
        try {
            String username = request.get("username");
            String password = request.get("password");

            User user = userService.login(username, password);

            // 生成token
            String token = UUID.randomUUID().toString();
            // 存储 token方法存储 token
            AuthInterceptor.addToken(token, user.getId());

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", user);

            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public Result<String> logout(@RequestHeader("Authorization") String token) {
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        AuthInterceptor.removeToken(token);
        return Result.success("退出成功");
    }

    @GetMapping("/verify")
    public Result<User> verify(@RequestHeader("Authorization") String token) {
        try {
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Integer userId = AuthInterceptor.getUserId(token);
            if (userId == null) {
                return Result.error("token无效");
            }
            User user = userService.getUserById(userId);
            if (user == null) {
                return Result.error("用户不存在");
            }
            return Result.success(user);
        } catch (Exception e) {
            return Result.error("验证失败");
        }
    }
}

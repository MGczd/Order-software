package com.fg.fgcoffee.controller;

import com.fg.fgcoffee.entity.User;
import com.fg.fgcoffee.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        log.info("==> POST /api/login, body keys: {}", body.keySet());
        Map<String, Object> response = new HashMap<>();
        String account = body.get("account");
        String password = body.get("password");
        if (account == null || account.trim().isEmpty()) {
            response.put("code", 400);
            response.put("message", "请输入邮箱或用户名");
            return response;
        }
        if (password == null || password.isEmpty()) {
            response.put("code", 400);
            response.put("message", "密码不能为空");
            return response;
        }
        try {
            User dbUser = userService.verifyLoginByAccount(account.trim(), password);
            if (dbUser != null) {
                Map<String, Object> data = new HashMap<>();
                data.put("id", dbUser.getId());
                data.put("username", dbUser.getUsername() != null ? dbUser.getUsername() : account);
                data.put("email", dbUser.getEmail());
                data.put("phone", dbUser.getPhone() != null ? dbUser.getPhone() : "");
                data.put("image", dbUser.getImage() != null ? dbUser.getImage() : "");
                response.put("code", 200);
                response.put("message", "登录成功");
                response.put("data", data);
            } else {
                response.put("code", 401);
                response.put("message", "邮箱/用户名或密码错误");
            }
        } catch (Exception e) {
            log.error("Login failed", e);
            response.put("code", 500);
            response.put("message", "登录失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody Map<String, String> body) {
        log.info("==> POST /api/register, body keys: {}", body.keySet());
        Map<String, Object> response = new HashMap<>();
        String nickname = body.get("nickname");
        String email = body.get("email");
        String password = body.get("password");
        if (nickname == null || nickname.isEmpty()) {
            response.put("code", 400);
            response.put("message", "昵称不能为空");
            return response;
        }
        if (email == null || email.isEmpty()) {
            response.put("code", 400);
            response.put("message", "邮箱不能为空");
            return response;
        }
        if (password == null || password.isEmpty()) {
            response.put("code", 400);
            response.put("message", "密码不能为空");
            return response;
        }
        try {
            User user = new User();
            user.setUsername(nickname);
            user.setEmail(email);
            user.setPassword(password);
            userService.insert(user);
            response.put("code", 200);
            response.put("message", "注册成功");
        } catch (Exception e) {
            log.error("Register failed", e);
            response.put("code", 500);
            response.put("message", "注册失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/user/profile")
    public Map<String, Object> getProfile(@RequestParam Integer userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userService.getById(userId);
            if (user == null) {
                response.put("code", 404);
                response.put("message", "用户不存在");
                return response;
            }
            Map<String, Object> data = new HashMap<>();
            data.put("id", user.getId());
            data.put("username", user.getUsername());
            data.put("email", user.getEmail());
            data.put("phone", user.getPhone() != null ? user.getPhone() : "");
            data.put("image", user.getImage() != null ? user.getImage() : "");
            response.put("code", 200);
            response.put("data", data);
            response.put("message", "success");
        } catch (Exception e) {
            log.error("Failed to get profile", e);
            response.put("code", 500);
            response.put("message", "获取失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/user/profile")
    public Map<String, Object> updateProfile(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String idStr = body.get("id");
            if (idStr == null) {
                response.put("code", 400);
                response.put("message", "用户ID不能为空");
                return response;
            }
            Integer id = Integer.valueOf(idStr);
            String nickname = body.get("nickname");
            String email = body.get("email");
            String phone = body.get("phone");
            String image = body.get("image");

            int result = userService.updateProfile(id, nickname, email, phone, image);
            if (result > 0) {
                response.put("code", 200);
                response.put("message", "保存成功");
            } else {
                response.put("code", 404);
                response.put("message", "用户不存在");
            }
        } catch (Exception e) {
            log.error("Failed to update profile", e);
            response.put("code", 500);
            response.put("message", "保存失败: " + e.getMessage());
        }
        return response;
    }
}

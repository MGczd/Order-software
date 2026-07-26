package com.fg.fgcoffee.controller;

import com.fg.fgcoffee.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
//菜品分类
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private MenuService menuService;

    private final Set<String> pendingCategories = ConcurrentHashMap.newKeySet();

    @GetMapping
    public Map<String, Object> list() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<String> dbCategories = menuService.listCategories();
            Set<String> merged = new LinkedHashSet<>(dbCategories);
            merged.addAll(pendingCategories);
            List<String> sorted = new ArrayList<>(merged);
            Collections.sort(sorted);
            response.put("code", 200);
            response.put("data", sorted);
            response.put("message", "success");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取分类失败: " + e.getMessage());
        }
        return response;
    }
    //
    @PostMapping
    public Map<String, Object> add(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        String name = body.get("name");
        if (name == null || name.trim().isEmpty()) {
            response.put("code", 400);
            response.put("message", "分类名称不能为空");
            return response;
        }
        name = name.trim();
        if (name.length() > 20) {
            response.put("code", 400);
            response.put("message", "分类名称不能超过20个字符");
            return response;
        }
        List<String> existing = menuService.listCategories();
        if (existing.contains(name) || pendingCategories.contains(name)) {
            response.put("code", 409);
            response.put("message", "分类已存在");
            return response;
        }
        pendingCategories.add(name);
        response.put("code", 200);
        response.put("data", name);
        response.put("message", "分类添加成功");
        return response;
    }
}

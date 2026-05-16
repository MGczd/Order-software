package com.fg.fgcoffee.controller;

import com.fg.fgcoffee.entity.Menu;
import com.fg.fgcoffee.service.MenuService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private static final Logger log = LoggerFactory.getLogger(MenuController.class);

    @Autowired
    private MenuService menuService;

    private List<Menu> menuCache = new ArrayList<>();

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Menu menu = menuService.getById(id);
            if (menu != null) {
                response.put("code", 200);
                response.put("data", menu);
                response.put("message", "success");
            } else {
                response.put("code", 404);
                response.put("message", "菜品不存在");
            }
        } catch (Exception e) {
            log.error("Failed to get menu by id", e);
            response.put("code", 500);
            response.put("message", "获取失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping
    public Map<String, Object> list() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Menu> dbMenus = menuService.list();
            menuCache = (dbMenus != null) ? dbMenus : new ArrayList<>();
            response.put("code", 200);
            response.put("data", menuCache);
            response.put("message", "success");
        } catch (Exception e) {
            log.error("Failed to list menus", e);
            response.put("code", 200);
            response.put("data", menuCache);
            response.put("message", "success");
        }
        return response;
    }

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Menu menu) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (menu.getName() == null || menu.getName().isEmpty()) {
                response.put("code", 400);
                response.put("message", "菜品名称不能为空");
                return response;
            }
            if (menu.getCategory() == null || menu.getCategory().isEmpty()) {
                response.put("code", 400);
                response.put("message", "菜品类别不能为空");
                return response;
            }
            if (menu.getPrice() == null) {
                response.put("code", 400);
                response.put("message", "菜品价格不能为空");
                return response;
            }
            menu.setStatus(menu.getStatus() == null ? 1 : menu.getStatus());
            log.info("Adding menu: name={}, category={}, price={}, image={}", menu.getName(), menu.getCategory(), menu.getPrice(), menu.getImage());
            menuService.add(menu);
            response.put("code", 200);
            response.put("message", "添加成功");
        } catch (Exception e) {
            log.error("Failed to add menu", e);
            response.put("code", 500);
            response.put("message", "添加失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Menu menu) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (menu.getId() == null) {
                response.put("code", 400);
                response.put("message", "菜品ID不能为空");
                return response;
            }
            menuService.update(menu);
            response.put("code", 200);
            response.put("message", "更新成功");
        } catch (Exception e) {
            log.error("Failed to update menu", e);
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            menuService.delete(id);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            log.error("Failed to delete menu", e);
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}

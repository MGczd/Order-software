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

/**
 * 菜单控制器：处理菜品的增删改查
 */
@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private static final Logger log = LoggerFactory.getLogger(MenuController.class);

    @Autowired
    private MenuService menuService;

    /** 本地缓存，作为接口降级时的兜底数据 */
    private List<Menu> menuCache = new ArrayList<>();

    /** 按 ID 查询单个菜品 */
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

    /** 获取全部菜品列表，失败时返回缓存数据 */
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

    /**
     * 添加菜品
     * 特殊菜品（status=0）：价格可为空，自动设为 0，点餐时需手动输入金额
     * 普通菜品（status=1）：价格必填
     */
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Menu menu) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 校验名称
            if (menu.getName() == null || menu.getName().isEmpty()) {
                response.put("code", 400);
                response.put("message", "菜品名称不能为空");
                return response;
            }
            // 校验类别
            if (menu.getCategory() == null || menu.getCategory().isEmpty()) {
                response.put("code", 400);
                response.put("message", "菜品类别不能为空");
                return response;
            }
            // 先设置状态默认值
            menu.setStatus(menu.getStatus() == null ? 1 : menu.getStatus());
            // 价格校验：特殊菜品允许为空
            if (menu.getPrice() == null) {
                if (menu.getStatus() != null && menu.getStatus() == 0) {
                    // 特殊菜品价格默认为 0，点餐时由用户手动输入
                    menu.setPrice(java.math.BigDecimal.ZERO);
                } else {
                    response.put("code", 400);
                    response.put("message", "非特殊菜品价格不能为空");
                    return response;
                }
            }
            log.info("Adding menu: name={}, category={}, price={}, image={}",
                    menu.getName(), menu.getCategory(), menu.getPrice(), menu.getImage());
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

    /** 更新菜品信息 */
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

    /** 删除菜品 */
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

    /** 批量更新菜品（价格、库存等） */
    @PostMapping("/batch-update")
    public Map<String, Object> batchUpdate(@RequestBody List<Menu> menus) {
        Map<String, Object> response = new HashMap<>();
        try {
            menuService.batchUpdate(menus);
            response.put("code", 200);
            response.put("message", "批量更新成功");
        } catch (Exception e) {
            log.error("Failed to batch update menus", e);
            response.put("code", 500);
            response.put("message", "批量更新失败: " + e.getMessage());
        }
        return response;
    }
}
package com.fg.fgcoffee.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fg.fgcoffee.entity.Dish;
import com.fg.fgcoffee.mapper.DishMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dish")
public class DishController {

    private static final Logger log = LoggerFactory.getLogger(DishController.class);

    @Autowired
    private DishMapper dishMapper;

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            Integer seatid = body.get("seatid") != null ? Integer.valueOf(body.get("seatid").toString()) : null;
            Integer dishid = body.get("dishid") != null ? Integer.valueOf(body.get("dishid").toString()) : null;
            BigDecimal dishprice = body.get("dishprice") != null ? new BigDecimal(body.get("dishprice").toString()) : BigDecimal.ZERO;
            Integer dishsum = body.get("dishsum") != null ? Integer.valueOf(body.get("dishsum").toString()) : 1;

            if (seatid == null || dishid == null) {
                response.put("code", 400);
                response.put("message", "座位ID和菜品ID不能为空");
                return response;
            }

            // 查找该座位下是否已有相同菜品
            QueryWrapper<Dish> wrapper = new QueryWrapper<>();
            wrapper.eq("seatid", seatid).eq("dishid", dishid);
            Dish existing = dishMapper.selectOne(wrapper);

            if (existing != null) {
                existing.setDishsum(dishsum > 0 ? dishsum : 1);
                existing.setDishprice(dishprice);
                dishMapper.updateById(existing);
                response.put("data", existing.getId());
                response.put("message", "更新成功");
            } else {
                Dish dish = new Dish();
                dish.setSeatid(seatid);
                dish.setDishid(dishid);
                dish.setDishprice(dishprice);
                dish.setDishsum(dishsum > 0 ? dishsum : 1);
                dish.setComment(body.get("comment") != null ? body.get("comment").toString() : "");
                dishMapper.insert(dish);
                response.put("data", dish.getId());
                response.put("message", "添加成功");
            }
            response.put("code", 200);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "操作失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/seat/{seatId}")
    public Map<String, Object> listBySeat(@PathVariable Integer seatId) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Dish> wrapper = new QueryWrapper<>();
            wrapper.eq("seatid", seatId);
            List<Dish> dishes = dishMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", dishes);
            response.put("message", "success");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("data", null);
            response.put("message", "查询失败: " + e.getMessage());
        }
        return response;
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            Dish dish = dishMapper.selectById(id);
            if (dish == null) {
                response.put("code", 404);
                response.put("message", "订单菜品不存在");
                return response;
            }
            if (body.containsKey("dishsum")) {
                Integer sum = Integer.valueOf(body.get("dishsum").toString());
                if (sum <= 0) {
                    response.put("code", 400);
                    response.put("message", "数量必须大于0，请使用删除接口移除菜品");
                    return response;
                }
                dish.setDishsum(sum);
            }
            if (body.containsKey("dishprice")) {
                dish.setDishprice(new BigDecimal(body.get("dishprice").toString()));
            }
            if (body.containsKey("comment")) {
                dish.setComment(body.get("comment") != null ? body.get("comment").toString() : "");
            }
            dishMapper.updateById(dish);
            log.info("Updated dish id={}, sum={}, comment={}", id, dish.getDishsum(), dish.getComment());
            response.put("code", 200);
            response.put("message", "更新成功");
        } catch (Exception e) {
            log.error("Failed to update dish id={}", id, e);
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            dishMapper.deleteById(id);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/seat/{seatId}")
    public Map<String, Object> deleteBySeat(@PathVariable Integer seatId) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Dish> wrapper = new QueryWrapper<>();
            wrapper.eq("seatid", seatId);
            dishMapper.delete(wrapper);
            response.put("code", 200);
            response.put("message", "清空成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "清空失败: " + e.getMessage());
        }
        return response;
    }
}

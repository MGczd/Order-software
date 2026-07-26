package com.fg.fgcoffee.controller;

import com.fg.fgcoffee.entity.Dish;
import com.fg.fgcoffee.service.OrderService;
import com.fg.fgcoffee.service.OrderService.OrderSaveResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单控制器：处理点单相关的菜品增删改查
 */
@RestController
@RequestMapping("/api/dish")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderService orderService;

    /** 添加/增加菜品 */
    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            Integer seatid = body.get("seatid") != null ? Integer.valueOf(body.get("seatid").toString()) : null;
            Integer dishid = body.get("dishid") != null ? Integer.valueOf(body.get("dishid").toString()) : null;
            BigDecimal dishprice = body.get("dishprice") != null ? new BigDecimal(body.get("dishprice").toString()) : BigDecimal.ZERO;
            String comment = body.get("comment") != null ? body.get("comment").toString() : "";

            if (seatid == null || dishid == null) {
                response.put("code", 400);
                response.put("message", "座位ID和菜品ID不能为空");
                return response;
            }

            OrderSaveResult result = orderService.addItem(seatid, dishid, dishprice, comment);
            response.put("code", 200);
            response.put("data", result.getDish().getId());
            response.put("message", "update".equals(result.getAction()) ? "更新成功" : "添加成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "操作失败: " + e.getMessage());
        }
        return response;
    }

    /** 查询某座位的菜品列表 */
    @GetMapping("/seat/{seatId}")
    public Map<String, Object> listBySeat(@PathVariable Integer seatId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Dish> dishes = orderService.listBySeat(seatId);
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

    /** 更新菜品数量/价格/备注 */
    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable Integer id, @RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            Dish dish = orderService.getById(id);
            if (dish == null) {
                response.put("code", 404);
                response.put("message", "订单菜品不存在");
                return response;
            }
            if (body.containsKey("dishsum")) {
                Integer sum = Integer.valueOf(body.get("dishsum").toString());
                if (sum <= 0) {
                    response.put("code", 400);
                    response.put("message", "数量必须大于0");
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
            orderService.update(dish);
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

    /** 删除单条菜品，restoreInventory=false 时不恢复库存（结账场景） */
    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Integer id,
                                       @RequestParam(defaultValue = "true") boolean restoreInventory) {
        Map<String, Object> response = new HashMap<>();
        try {
            orderService.delete(id, restoreInventory);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }

    /** 清空某座位的全部菜品 */
    @DeleteMapping("/seat/{seatId}")
    public Map<String, Object> deleteBySeat(@PathVariable Integer seatId) {
        Map<String, Object> response = new HashMap<>();
        try {
            orderService.deleteBySeat(seatId);
            response.put("code", 200);
            response.put("message", "清空成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "清空失败: " + e.getMessage());
        }
        return response;
    }

    /** 结算菜品：将已确认的菜品转移至 pastdish 表并从 dish 表删除，未确认的特殊菜品保留 */
    @PostMapping("/settle")
    public Map<String, Object> settle(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            Object dishIdsObj = body.get("dishIds");
            Object billIdObj = body.get("billId");
            if (dishIdsObj == null || billIdObj == null) {
                response.put("code", 400);
                response.put("message", "dishIds和billId不能为空");
                return response;
            }
            Integer billId = Integer.valueOf(billIdObj.toString());
            @SuppressWarnings("unchecked")
            List<Integer> dishIds = ((List<Object>) dishIdsObj).stream()
                    .map(o -> Integer.valueOf(o.toString()))
                    .toList();
            String comment = body.get("comment") != null ? body.get("comment").toString() : null;
            orderService.settleToPastDish(dishIds, billId, comment);
            response.put("code", 200);
            response.put("message", "结算成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "结算失败: " + e.getMessage());
        }
        return response;
    }
}

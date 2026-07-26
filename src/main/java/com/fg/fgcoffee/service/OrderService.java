package com.fg.fgcoffee.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fg.fgcoffee.entity.Dish;
import com.fg.fgcoffee.entity.Menu;
import com.fg.fgcoffee.entity.PastDish;
import com.fg.fgcoffee.mapper.DishMapper;
import com.fg.fgcoffee.mapper.MenuMapper;
import com.fg.fgcoffee.mapper.PastDishMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 订单明细服务：处理点单时的菜品增删改查逻辑
 * <p>
 * 特殊菜品（menu.status=0）与普通菜品的区别：
 * - 普通菜品：同座位同菜品查重合并，数量 +1
 * - 特殊菜品：每次点单都新增一行记录，支持不同定价
 */
@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private MenuMapper menuMapper;

    @Autowired
    private PastDishMapper pastDishMapper;

    /**
     * 添加菜品到指定座位
     *
     * @param seatid    座位 ID
     * @param dishid    菜品 ID
     * @param dishprice 菜品单价（特殊菜品由前端弹窗输入，普通菜品取菜单定价）
     * @param comment   备注
     * @return 操作结果（含 Dish 对象和操作类型 insert/update）
     */
    public OrderSaveResult addItem(Integer seatid, Integer dishid, BigDecimal dishprice, String comment) {
        // 查询菜品信息，判断是否为特殊菜品
        Menu menu = menuMapper.selectById(dishid);
        boolean isSpecial = menu != null && menu.getStatus() != null && menu.getStatus() == 0;
        String commentText = (comment != null) ? comment.trim() : "";

        // 普通菜品：同座位同菜品查重，存在则数量 +1
        if (!isSpecial) {
            QueryWrapper<Dish> wrapper = new QueryWrapper<>();
            wrapper.eq("seatid", seatid).eq("dishid", dishid);
            Dish existing = dishMapper.selectOne(wrapper);

            if (existing != null) {
                // 校验库存（-1 表示无限库存）
                if (menu != null && menu.getInventoryQuantity() != null
                        && menu.getInventoryQuantity() != -1 && menu.getInventoryQuantity() <= 0) {
                    throw new RuntimeException("库存不足");
                }
                existing.setDishsum(existing.getDishsum() + 1);
                existing.setDishprice(dishprice);
                if (!commentText.isEmpty()) {
                    existing.setComment(commentText);
                }
                dishMapper.updateById(existing);
                // 扣减库存（-1 表示无限库存，不扣减）
                if (menu != null && menu.getInventoryQuantity() != null && menu.getInventoryQuantity() != -1) {
                    menu.setInventoryQuantity(menu.getInventoryQuantity() - 1);
                    menuMapper.updateById(menu);
                }
                return new OrderSaveResult(existing, "update");
            }
        }

        // 校验库存（普通菜品首次添加，-1 表示无限库存）
        if (menu != null && !isSpecial && menu.getInventoryQuantity() != null
                && menu.getInventoryQuantity() != -1 && menu.getInventoryQuantity() <= 0) {
            throw new RuntimeException("库存不足");
        }

        // 特殊菜品或普通菜品首次点单：插入新行
        Dish dish = new Dish();
        dish.setSeatid(seatid);
        dish.setDishid(dishid);
        dish.setDishprice(dishprice);
        dish.setDishsum(1);
        dish.setComment(commentText);
        dishMapper.insert(dish);

        // 扣减库存（特殊菜品不扣库存，-1 表示无限库存）
        if (menu != null && !isSpecial && menu.getInventoryQuantity() != null && menu.getInventoryQuantity() != -1) {
            menu.setInventoryQuantity(menu.getInventoryQuantity() - 1);
            menuMapper.updateById(menu);
        }

        return new OrderSaveResult(dish, "insert");
    }

    /** 查询某座位的所有订单明细 */
    public List<Dish> listBySeat(Integer seatId) {
        QueryWrapper<Dish> wrapper = new QueryWrapper<>();
        wrapper.eq("seatid", seatId);
        return dishMapper.selectList(wrapper);
    }

    /** 根据主键查询订单明细 */
    public Dish getById(Integer id) {
        return dishMapper.selectById(id);
    }

    /** 更新订单明细（数量、价格、备注） */
    public int update(Dish dish) {
        return dishMapper.updateById(dish);
    }

    /** 删除单条订单明细，restoreInventory 为 true 时恢复对应菜品库存 */
    public int delete(Integer id, boolean restoreInventory) {
        Dish dish = dishMapper.selectById(id);
        if (dish != null && restoreInventory) {
            Menu menu = menuMapper.selectById(dish.getDishid());
            if (menu != null && menu.getStatus() != null && menu.getStatus() != 0
                    && menu.getInventoryQuantity() != null && menu.getInventoryQuantity() != -1
                    && dish.getDishsum() != null) {
                menu.setInventoryQuantity(menu.getInventoryQuantity() + dish.getDishsum());
                menuMapper.updateById(menu);
            }
        }
        return dishMapper.deleteById(id);
    }

    /** 清空某座位的所有订单明细，并恢复对应菜品库存 */
    public int deleteBySeat(Integer seatId) {
        QueryWrapper<Dish> wrapper = new QueryWrapper<>();
        wrapper.eq("seatid", seatId);
        List<Dish> dishes = dishMapper.selectList(wrapper);
        for (Dish dish : dishes) {
            Menu menu = menuMapper.selectById(dish.getDishid());
            if (menu != null && menu.getStatus() != null && menu.getStatus() != 0
                    && menu.getInventoryQuantity() != null && menu.getInventoryQuantity() != -1
                    && dish.getDishsum() != null) {
                menu.setInventoryQuantity(menu.getInventoryQuantity() + dish.getDishsum());
                menuMapper.updateById(menu);
            }
        }
        return dishMapper.delete(wrapper);
    }

    /** 查询全部订单明细 */
    public List<Dish> listAll() {
        return dishMapper.selectList(null);
    }

    /**
     * 结算菜品：将指定的 dish 数据转移至 pastdish 表，并删除对应的 dish 记录
     * 同一座位已结算的菜品共享同一个 orderid（当天唯一编号）
     * @param dishIds 要结算的 dish ID 列表
     * @param billId  账单 ID（存为 pastdish.bill_id，用于关联 bill 表）
     */
    public void settleToPastDish(List<Integer> dishIds, Integer billId, String comment) {
        String orderId = generateOrderId();
        log.info("settleToPastDish: dishIds={}, billId={}, orderId={}, comment={}", dishIds, billId, orderId, comment);
        if (dishIds == null || dishIds.isEmpty()) return;

        for (Integer dishId : dishIds) {
            Dish dish = dishMapper.selectById(dishId);
            if (dish == null) continue;

            PastDish past = new PastDish();
            past.setOrderid(orderId);
            past.setBillId(billId);
            past.setSeatid(dish.getSeatid());
            past.setDishid(dish.getDishid());
            past.setDishprice(dish.getDishprice());
            past.setDishsum(dish.getDishsum());
            past.setComment(comment != null ? comment : dish.getComment());
            pastDishMapper.insert(past);
            // 逐条删除已转移的 dish
            dishMapper.deleteById(dish.getId());
        }
        log.info("settleToPastDish: transferred {} dishes from dish to pastdish, orderId={}", dishIds.size(), orderId);
    }

    /**
     * 生成 orderid：格式为 YYYYMMDD + 两位序号（01 起），次日从 01 重新计数
     */
    private String generateOrderId() {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = today + "%";
        // 查询今日已有的最大 orderid
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<PastDish> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.likeRight("orderid", today).orderByDesc("orderid").last("LIMIT 1");
        PastDish last = pastDishMapper.selectList(wrapper).stream().findFirst().orElse(null);
        int seq;
        if (last != null && last.getOrderid() != null && last.getOrderid().length() == 10) {
            seq = Integer.parseInt(last.getOrderid().substring(8)) + 1;
        } else {
            seq = 1;
        }
        return today + String.format("%02d", seq);
    }

    // ========================================
    // 内部类：封装操作结果
    // ========================================

    /** 保存操作结果，包含操作后的 Dish 对象和操作类型 */
    public static class OrderSaveResult {
        private final Dish dish;
        private final String action; // "insert" 新增 或 "update" 数量合并

        public OrderSaveResult(Dish dish, String action) {
            this.dish = dish;
            this.action = action;
        }

        public Dish getDish() { return dish; }
        public String getAction() { return action; }
    }
}
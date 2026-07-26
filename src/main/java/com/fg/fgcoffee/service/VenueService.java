package com.fg.fgcoffee.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fg.fgcoffee.entity.Dish;
import com.fg.fgcoffee.entity.Menu;
import com.fg.fgcoffee.entity.Room;
import com.fg.fgcoffee.mapper.DishMapper;
import com.fg.fgcoffee.mapper.MenuMapper;
import com.fg.fgcoffee.mapper.RoomMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class VenueService {

    private static final Logger log = LoggerFactory.getLogger(VenueService.class);

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired(required = false)
    private MenuMapper menuMapper;

    // ---- 座位列表 ----

    public List<Map<String, Object>> getSeatsWithStatus() {
        List<Room> dbRooms = roomMapper.selectList(null);
        Set<Integer> occupiedSeatIds = getOccupiedSeatIds();

        List<Map<String, Object>> list = new ArrayList<>();
        if (dbRooms != null) {
            for (Room room : dbRooms) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", room.getId());
                item.put("category", room.getCategory());
                item.put("status", occupiedSeatIds.contains(room.getId()) ? "已占用" : room.getStatus());
                list.add(item);
            }
        }
        return list;
    }

    // ---- 已占用房间 ----

    public List<Map<String, Object>> getOccupiedRooms() {
        List<Room> allRooms = roomMapper.selectList(null);
        Set<Integer> occupiedSeatIds = getOccupiedSeatIds();
        Map<Integer, Room> roomMap = buildRoomMap(allRooms);

        List<Map<String, Object>> occupiedList = new ArrayList<>();
        for (Integer seatId : occupiedSeatIds) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", seatId);
            Room r = roomMap.get(seatId);
            item.put("category", r != null ? r.getCategory() : "未知");
            item.put("status", "已占用");
            occupiedList.add(item);
        }
        return occupiedList;
    }

    // ---- 已占用房间详情（含菜品） ----

    public List<Map<String, Object>> getOccupiedRoomsDetail() {
        List<Room> allRooms = roomMapper.selectList(null);
        List<Dish> allDishes = dishMapper.selectList(null);
        Map<Integer, Room> roomMap = buildRoomMap(allRooms);

        Map<Integer, Map<String, Object>> seatMap = new LinkedHashMap<>();
        Map<Integer, BigDecimal> seatTotal = new HashMap<>();
        Map<Integer, Integer> seatCount = new HashMap<>();

        if (allDishes != null) {
            for (Dish dish : allDishes) {
                Integer seatId = dish.getSeatid();
                if (seatId == null) continue;

                seatMap.computeIfAbsent(seatId, k -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", seatId);
                    Room r = roomMap.get(seatId);
                    item.put("category", r != null ? r.getCategory() : "未知");
                    item.put("status", "已占用");
                    item.put("dishes", new ArrayList<Map<String, Object>>());
                    seatCount.put(seatId, 0);
                    seatTotal.put(seatId, BigDecimal.ZERO);
                    return item;
                });

                int qty = dish.getDishsum() != null ? dish.getDishsum() : 0;
                BigDecimal price = dish.getDishprice() != null ? dish.getDishprice() : BigDecimal.ZERO;
                BigDecimal subtotal = price.multiply(BigDecimal.valueOf(qty));

                seatCount.merge(seatId, qty, (a, b) -> a + b);
                seatTotal.merge(seatId, subtotal, (a, b) -> a.add(b));

                Map<String, Object> dishItem = new HashMap<>();
                dishItem.put("id", dish.getId());
                dishItem.put("dishid", dish.getDishid());
                dishItem.put("dishprice", dish.getDishprice());
                dishItem.put("dishsum", dish.getDishsum());
                dishItem.put("comment", dish.getComment() != null ? dish.getComment() : "");
                dishItem.put("subtotal", subtotal);

                @SuppressWarnings("unchecked")
                List<Map<String, Object>> dishes = (List<Map<String, Object>>) seatMap.get(seatId).get("dishes");
                dishes.add(dishItem);
            }
        }

        for (Map.Entry<Integer, Map<String, Object>> entry : seatMap.entrySet()) {
            entry.getValue().put("dishCount", seatCount.getOrDefault(entry.getKey(), 0));
            entry.getValue().put("totalAmount", seatTotal.getOrDefault(entry.getKey(), BigDecimal.ZERO));
        }

        return new ArrayList<>(seatMap.values());
    }

    // ---- 座位详情 ----

    public Map<String, Object> getSeatDetail(Integer seatId) {
        Room room = roomMapper.selectById(seatId);
        if (room == null) return null;

        Map<String, Object> data = new HashMap<>();
        data.put("id", room.getId());
        data.put("category", room.getCategory());
        data.put("status", room.getStatus());

        QueryWrapper<Dish> dishWrapper = new QueryWrapper<>();
        dishWrapper.eq("seatid", seatId);
        List<Dish> dishes = dishMapper.selectList(dishWrapper);

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<Map<String, Object>> dishList = new ArrayList<>();
        if (dishes != null) {
            for (Dish dish : dishes) {
                BigDecimal subtotal = (dish.getDishprice() != null ? dish.getDishprice() : BigDecimal.ZERO)
                        .multiply(BigDecimal.valueOf(dish.getDishsum() != null ? dish.getDishsum() : 0));
                totalAmount = totalAmount.add(subtotal);

                Map<String, Object> dishItem = new HashMap<>();
                dishItem.put("id", dish.getId());
                dishItem.put("dishid", dish.getDishid());
                dishItem.put("dishprice", dish.getDishprice());
                dishItem.put("dishsum", dish.getDishsum());
                dishItem.put("comment", dish.getComment() != null ? dish.getComment() : "");
                dishItem.put("subtotal", subtotal);
                dishList.add(dishItem);
            }
        }
        data.put("dishes", dishList);
        data.put("totalAmount", totalAmount);
        return data;
    }

    // ---- 房间 CRUD ----

    public Room getRoomById(Integer id) {
        return roomMapper.selectById(id);
    }

    public boolean updateRoomStatus(Integer id, String status) {
        Room room = roomMapper.selectById(id);
        if (room == null) return false;
        room.setStatus(status);
        roomMapper.updateById(room);
        return true;
    }

    public void addSeat(String category, String status) {
        Room room = new Room();
        room.setCategory(category);
        room.setStatus(status != null ? status : "空闲");
        roomMapper.insert(room);
    }

    public boolean updateSeat(Integer id, String category, String status) {
        Room room = roomMapper.selectById(id);
        if (room == null) return false;
        room.setCategory(category);
        room.setStatus(status != null ? status : "空闲");
        roomMapper.updateById(room);
        return true;
    }

    public boolean deleteSeat(Integer id) {
        Room room = roomMapper.selectById(id);
        if (room == null) return false;

        // 删除该座位下所有菜品
        QueryWrapper<Dish> dishWrapper = new QueryWrapper<>();
        dishWrapper.eq("seatid", id);
        List<Dish> dishes = dishMapper.selectList(dishWrapper);
        if (dishes != null) {
            for (Dish d : dishes) {
                dishMapper.deleteById(d.getId());
            }
        }
        roomMapper.deleteById(id);
        return true;
    }

    // ---- 转台 ----

    /**
     * 将 fromSeatId 的所有菜品转移到 toSeatId。
     * 普通菜品相同 dishid 会合并数量，特殊菜品不合并（逐条转移，保留独立定价）。
     * 转移后原座位状态重置为空闲。
     *
     * @return 目标座位ID
     */
    public int transferSeat(Integer fromId, Integer toId) {
        // 预先加载 special 标记集合
        Set<Integer> specialDishIds = new HashSet<>();
        if (menuMapper != null) {
            List<Menu> menus = menuMapper.selectList(null);
            if (menus != null) {
                for (Menu m : menus) {
                    if (m.getStatus() != null && m.getStatus() == 0) {
                        specialDishIds.add(m.getId());
                    }
                }
            }
        }

        QueryWrapper<Dish> srcWrapper = new QueryWrapper<>();
        srcWrapper.eq("seatid", fromId);
        List<Dish> srcDishes = dishMapper.selectList(srcWrapper);

        QueryWrapper<Dish> tgtWrapper = new QueryWrapper<>();
        tgtWrapper.eq("seatid", toId);
        List<Dish> tgtDishes = dishMapper.selectList(tgtWrapper);

        int mergedCount = 0;
        for (Dish src : srcDishes) {
            boolean isSpecial = specialDishIds.contains(src.getDishid());

            Dish match = null;
            // 特殊菜品不合并，普通菜品按 dishid 查重
            if (!isSpecial && tgtDishes != null) {
                for (Dish tgt : tgtDishes) {
                    if (tgt.getDishid() != null && tgt.getDishid().equals(src.getDishid())) {
                        match = tgt;
                        break;
                    }
                }
            }

            if (match != null) {
                // 普通菜品合并数量
                match.setDishsum(match.getDishsum() + src.getDishsum());
                dishMapper.updateById(match);
                dishMapper.deleteById(src.getId());
                mergedCount++;
            } else {
                // 直接改座位号
                src.setSeatid(toId);
                dishMapper.updateById(src);
                // 同步更新 tgtDishes，避免后续重复条目
                if (!isSpecial) {
                    tgtDishes.add(src);
                }
            }
        }

        // 原座位恢复空闲
        Room fromRoom = roomMapper.selectById(fromId);
        if (fromRoom != null) {
            fromRoom.setStatus("空闲");
            roomMapper.updateById(fromRoom);
        }
        // 目标座位也更新一下（触发状态变更）
        Room toRoom = roomMapper.selectById(toId);
        if (toRoom != null) {
            roomMapper.updateById(toRoom);
        }

        log.info("Transferred {} dishes ({} merged) from seat {} to seat {}", srcDishes.size(), mergedCount, fromId, toId);
        return toId;
    }

    // ---- 内部工具方法 ----

    private Set<Integer> getOccupiedSeatIds() {
        Set<Integer> occupied = new HashSet<>();
        List<Dish> allDishes = dishMapper.selectList(null);
        if (allDishes != null) {
            for (Dish d : allDishes) {
                if (d.getSeatid() != null) {
                    occupied.add(d.getSeatid());
                }
            }
        }
        return occupied;
    }

    private Map<Integer, Room> buildRoomMap(List<Room> rooms) {
        Map<Integer, Room> map = new HashMap<>();
        if (rooms != null) {
            for (Room r : rooms) {
                map.put(r.getId(), r);
            }
        }
        return map;
    }
}

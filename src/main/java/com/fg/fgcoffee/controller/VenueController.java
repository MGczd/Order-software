package com.fg.fgcoffee.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fg.fgcoffee.entity.Dish;
import com.fg.fgcoffee.entity.Room;
import com.fg.fgcoffee.mapper.DishMapper;
import com.fg.fgcoffee.mapper.RoomMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class VenueController {

    private static final Logger log = LoggerFactory.getLogger(VenueController.class);

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private DishMapper dishMapper;

    @GetMapping("/seats")
    public Map<String, Object> getSeats() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Room> dbRooms = roomMapper.selectList(null);
            List<Dish> allDishes = dishMapper.selectList(null);
            java.util.Set<Integer> occupiedSeatIds = new java.util.HashSet<>();
            if (allDishes != null) {
                for (Dish d : allDishes) {
                    if (d.getSeatid() != null) {
                        occupiedSeatIds.add(d.getSeatid());
                    }
                }
            }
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
            response.put("code", 200);
            response.put("data", list);
            response.put("message", "success");
        } catch (Exception e) {
            log.error("Failed to get seats", e);
            response.put("code", 500);
            response.put("data", new ArrayList<>());
            response.put("message", "获取座位失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/occupied-rooms")
    public Map<String, Object> getOccupiedRooms() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Room> allRooms = roomMapper.selectList(null);
            List<Dish> allDishes = dishMapper.selectList(null);
            java.util.Set<Integer> occupiedSeatIds = new java.util.HashSet<>();
            if (allDishes != null) {
                for (Dish d : allDishes) {
                    if (d.getSeatid() != null) {
                        occupiedSeatIds.add(d.getSeatid());
                    }
                }
            }
            java.util.Map<Integer, Room> roomMap = new java.util.LinkedHashMap<>();
            if (allRooms != null) {
                for (Room r : allRooms) {
                    roomMap.put(r.getId(), r);
                }
            }
            List<Map<String, Object>> occupiedList = new ArrayList<>();
            for (Integer seatId : occupiedSeatIds) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", seatId);
                Room r = roomMap.get(seatId);
                item.put("category", r != null ? r.getCategory() : "未知");
                item.put("status", "已占用");
                occupiedList.add(item);
            }
            response.put("code", 200);
            response.put("data", occupiedList);
            response.put("message", "success");
        } catch (Exception e) {
            log.error("Failed to get occupied rooms", e);
            response.put("code", 500);
            response.put("data", new ArrayList<>());
            response.put("message", "查询失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/occupied-rooms-detail")
    public Map<String, Object> getOccupiedRoomsDetail() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Room> allRooms = roomMapper.selectList(null);
            List<Dish> allDishes = dishMapper.selectList(null);
            java.util.Map<Integer, Room> roomMap = new java.util.HashMap<>();
            if (allRooms != null) {
                for (Room r : allRooms) {
                    roomMap.put(r.getId(), r);
                }
            }
            java.util.Map<Integer, Map<String, Object>> seatMap = new java.util.LinkedHashMap<>();
            java.util.Map<Integer, BigDecimal> seatTotal = new java.util.HashMap<>();
            java.util.Map<Integer, Integer> seatCount = new java.util.HashMap<>();
            if (allDishes != null) {
                for (Dish dish : allDishes) {
                    Integer seatId = dish.getSeatid();
                    if (seatId == null) continue;
                    if (!seatMap.containsKey(seatId)) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("id", seatId);
                        Room r = roomMap.get(seatId);
                        item.put("category", r != null ? r.getCategory() : "未知");
                        item.put("status", "已占用");
                        item.put("dishes", new ArrayList<Map<String, Object>>());
                        seatMap.put(seatId, item);
                        seatCount.put(seatId, 0);
                        seatTotal.put(seatId, BigDecimal.ZERO);
                    }

                    int qty = dish.getDishsum() != null ? dish.getDishsum() : 0;
                    BigDecimal price = dish.getDishprice() != null ? dish.getDishprice() : BigDecimal.ZERO;
                    BigDecimal subtotal = price.multiply(BigDecimal.valueOf(qty));

                    seatCount.put(seatId, seatCount.get(seatId) + qty);
                    seatTotal.put(seatId, seatTotal.get(seatId).add(subtotal));

                    Map<String, Object> dishItem = new HashMap<>();
                    dishItem.put("dishid", dish.getDishid());
                    dishItem.put("dishprice", dish.getDishprice());
                    dishItem.put("dishsum", dish.getDishsum());
                    dishItem.put("subtotal", subtotal);
                    ((List<Map<String, Object>>) seatMap.get(seatId).get("dishes")).add(dishItem);
                }
            }
            for (Map.Entry<Integer, Map<String, Object>> entry : seatMap.entrySet()) {
                entry.getValue().put("dishCount", seatCount.getOrDefault(entry.getKey(), 0));
                entry.getValue().put("totalAmount", seatTotal.getOrDefault(entry.getKey(), BigDecimal.ZERO));
            }
            response.put("code", 200);
            response.put("data", new ArrayList<>(seatMap.values()));
            response.put("message", "success");
        } catch (Exception e) {
            log.error("Failed to get occupied rooms detail", e);
            response.put("code", 500);
            response.put("data", new ArrayList<>());
            response.put("message", "查询失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/seat-detail/{seatId}")
    public Map<String, Object> getSeatDetail(@PathVariable Integer seatId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Room room = roomMapper.selectById(seatId);
            if (room == null) {
                response.put("code", 404);
                response.put("message", "座位不存在");
                return response;
            }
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
                    dishItem.put("dishid", dish.getDishid());
                    dishItem.put("dishprice", dish.getDishprice());
                    dishItem.put("dishsum", dish.getDishsum());
                    dishItem.put("subtotal", subtotal);
                    dishList.add(dishItem);
                }
            }
            data.put("dishes", dishList);
            data.put("totalAmount", totalAmount);

            response.put("code", 200);
            response.put("data", data);
            response.put("message", "success");
        } catch (Exception e) {
            log.error("Failed to get seat detail", e);
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/update-room-status")
    public Map<String, Object> updateRoomStatus(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String idStr = body.get("id");
            String status = body.get("status");
            if (idStr == null || status == null) {
                response.put("code", 400);
                response.put("message", "参数不完整");
                return response;
            }
            Room room = roomMapper.selectById(Integer.valueOf(idStr));
            if (room != null) {
                room.setStatus(status);
                roomMapper.updateById(room);
                response.put("code", 200);
                response.put("message", "更新成功");
            } else {
                response.put("code", 404);
                response.put("message", "座位不存在");
            }
        } catch (Exception e) {
            log.error("Failed to update room status", e);
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/transfer-seat")
    public Map<String, Object> transferSeat(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String fromIdStr = body.get("fromSeatId");
            String toIdStr = body.get("toSeatId");
            if (fromIdStr == null || toIdStr == null) {
                response.put("code", 400);
                response.put("message", "参数不完整：需要 fromSeatId 和 toSeatId");
                return response;
            }
            int fromId = Integer.parseInt(fromIdStr);
            int toId = Integer.parseInt(toIdStr);
            if (fromId == toId) {
                response.put("code", 400);
                response.put("message", "不能转移到相同座位");
                return response;
            }
            Room toRoom = roomMapper.selectById(toId);
            if (toRoom == null) {
                response.put("code", 404);
                response.put("message", "目标座位不存在");
                return response;
            }

            QueryWrapper<Dish> srcWrapper = new QueryWrapper<>();
            srcWrapper.eq("seatid", fromId);
            List<Dish> srcDishes = dishMapper.selectList(srcWrapper);

            QueryWrapper<Dish> tgtWrapper = new QueryWrapper<>();
            tgtWrapper.eq("seatid", toId);
            List<Dish> tgtDishes = dishMapper.selectList(tgtWrapper);

            int mergedCount = 0;
            for (Dish src : srcDishes) {
                Dish match = null;
                if (tgtDishes != null) {
                    for (Dish tgt : tgtDishes) {
                        if (tgt.getDishid() != null && tgt.getDishid().equals(src.getDishid())) {
                            match = tgt;
                            break;
                        }
                    }
                }
                if (match != null) {
                    match.setDishsum(match.getDishsum() + src.getDishsum());
                    match.setDishprice(src.getDishprice());
                    dishMapper.updateById(match);
                    dishMapper.deleteById(src.getId());
                    mergedCount++;
                } else {
                    src.setSeatid(toId);
                    dishMapper.updateById(src);
                }
            }

            Room fromRoom = roomMapper.selectById(fromId);
            if (fromRoom != null) {
                fromRoom.setStatus("空闲");
                roomMapper.updateById(fromRoom);
            }
            roomMapper.updateById(toRoom);
            log.info("Transferred {} dishes from seat {} to seat {}", srcDishes.size(), fromId, toId);
            response.put("code", 200);
            response.put("data", toId);
            response.put("message", "转台成功");
        } catch (Exception e) {
            log.error("Failed to transfer seat", e);
            response.put("code", 500);
            response.put("message", "转移失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/add-seat")
    public Map<String, Object> addSeat(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String category = body.get("category");
            String status = body.getOrDefault("status", "空闲");
            if (category == null || category.trim().isEmpty()) {
                response.put("code", 400);
                response.put("message", "名称不能为空");
                return response;
            }
            Room room = new Room();
            room.setCategory(category.trim());
            room.setStatus(status.trim());
            roomMapper.insert(room);
            response.put("code", 200);
            response.put("message", "添加成功");
        } catch (Exception e) {
            log.error("Failed to add seat", e);
            response.put("code", 500);
            response.put("message", "添加失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/update-seat")
    public Map<String, Object> updateSeat(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String idStr = body.get("id");
            String category = body.get("category");
            String status = body.getOrDefault("status", "空闲");
            if (idStr == null || category == null || category.trim().isEmpty()) {
                response.put("code", 400);
                response.put("message", "参数不完整");
                return response;
            }
            Room room = roomMapper.selectById(Integer.valueOf(idStr));
            if (room != null) {
                room.setCategory(category.trim());
                room.setStatus(status.trim());
                roomMapper.updateById(room);
                response.put("code", 200);
                response.put("message", "修改成功");
            } else {
                response.put("code", 404);
                response.put("message", "座位不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "修改失败: " + e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/seat/{id}")
    public Map<String, Object> deleteSeat(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Room room = roomMapper.selectById(id);
            if (room == null) {
                response.put("code", 404);
                response.put("message", "座位不存在");
                return response;
            }
            QueryWrapper<Dish> dishWrapper = new QueryWrapper<>();
            dishWrapper.eq("seatid", id);
            List<Dish> dishes = dishMapper.selectList(dishWrapper);
            if (dishes != null && !dishes.isEmpty()) {
                for (Dish d : dishes) {
                    dishMapper.deleteById(d.getId());
                }
            }
            roomMapper.deleteById(id);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            log.error("Failed to delete seat", e);
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}

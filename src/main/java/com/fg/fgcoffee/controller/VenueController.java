package com.fg.fgcoffee.controller;

import com.fg.fgcoffee.entity.Room;
import com.fg.fgcoffee.service.VenueService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class VenueController {

    private static final Logger log = LoggerFactory.getLogger(VenueController.class);

    @Autowired
    private VenueService venueService;

    @GetMapping("/seats")
    public Map<String, Object> getSeats() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Map<String, Object>> list = venueService.getSeatsWithStatus();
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
            List<Map<String, Object>> occupiedList = venueService.getOccupiedRooms();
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
            List<Map<String, Object>> detail = venueService.getOccupiedRoomsDetail();
            response.put("code", 200);
            response.put("data", detail);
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
            Map<String, Object> data = venueService.getSeatDetail(seatId);
            if (data == null) {
                response.put("code", 404);
                response.put("message", "座位不存在");
                return response;
            }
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

    @PostMapping("/update-room-status")//更新座位状态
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
            boolean updated = venueService.updateRoomStatus(Integer.valueOf(idStr), status);
            if (updated) {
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

    @PostMapping("/transfer-seat")//转移座位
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
            Room toRoom = venueService.getRoomById(toId);
            if (toRoom == null) {
                response.put("code", 404);
                response.put("message", "目标座位不存在");
                return response;
            }

            int targetId = venueService.transferSeat(fromId, toId);
            response.put("code", 200);
            response.put("data", targetId);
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
            venueService.addSeat(category.trim(), status.trim());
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
            boolean updated = venueService.updateSeat(Integer.valueOf(idStr), category.trim(), status.trim());
            if (updated) {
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
            boolean deleted = venueService.deleteSeat(id);
            if (deleted) {
                response.put("code", 200);
                response.put("message", "删除成功");
            } else {
                response.put("code", 404);
                response.put("message", "座位不存在");
            }
        } catch (Exception e) {
            log.error("Failed to delete seat", e);
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}

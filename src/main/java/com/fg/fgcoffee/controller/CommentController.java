package com.fg.fgcoffee.controller;

import com.fg.fgcoffee.entity.Comment;
import com.fg.fgcoffee.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comment")//
@CrossOrigin(origins = "*")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Map<String, String> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            String text = body.get("comment");
            if (text == null || text.trim().isEmpty()) {
                response.put("code", 400);
                response.put("message", "备注内容不能为空");
                return response;
            }
            commentService.add(text.trim());
            response.put("code", 200);
            response.put("message", "添加成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "添加失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Comment> comments = commentService.list();
            response.put("code", 200);
            response.put("data", comments);
            response.put("message", "success");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "查询失败: " + e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> delete(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            commentService.delete(id);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}

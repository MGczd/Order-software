package com.fg.fgcoffee.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fg.fgcoffee.entity.Comment;
import com.fg.fgcoffee.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentMapper commentMapper;

    public Comment add(String text) {
        Comment comment = new Comment();
        comment.setComment(text);
        comment.setDate(LocalDateTime.now());
        commentMapper.insert(comment);
        return comment;
    }

    public List<Comment> list() {
        return commentMapper.selectList(
            new QueryWrapper<Comment>().orderByDesc("date")
        );
    }

    public int delete(Integer id) {
        return commentMapper.deleteById(id);
    }
}

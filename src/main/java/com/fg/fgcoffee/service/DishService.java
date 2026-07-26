package com.fg.fgcoffee.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fg.fgcoffee.entity.Dish;
import com.fg.fgcoffee.mapper.DishMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 菜品订单明细基础 CRUD
 */
@Service
public class DishService {

    @Autowired
    private DishMapper dishMapper;

    public List<Dish> listBySeat(Integer seatId) {
        QueryWrapper<Dish> wrapper = new QueryWrapper<>();
        wrapper.eq("seatid", seatId);
        return dishMapper.selectList(wrapper);
    }

    public Dish getById(Integer id) {
        return dishMapper.selectById(id);
    }

    public int update(Dish dish) {
        return dishMapper.updateById(dish);
    }

    public int delete(Integer id) {
        return dishMapper.deleteById(id);
    }

    public int deleteBySeat(Integer seatId) {
        QueryWrapper<Dish> wrapper = new QueryWrapper<>();
        wrapper.eq("seatid", seatId);
        return dishMapper.delete(wrapper);
    }

    public List<Dish> listAll() {
        return dishMapper.selectList(null);
    }
}

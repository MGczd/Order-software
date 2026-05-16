package com.fg.fgcoffee.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fg.fgcoffee.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MenuMapper extends BaseMapper<Menu> {

    @Select("SELECT DISTINCT category FROM menu WHERE category IS NOT NULL AND category != '' AND status = 1 ORDER BY category")
    List<String> selectDistinctCategories();
}

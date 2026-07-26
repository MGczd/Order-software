package com.fg.fgcoffee.service;

import com.fg.fgcoffee.entity.Menu;
import com.fg.fgcoffee.mapper.MenuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MenuService {

    @Autowired
    private MenuMapper menuMapper;

    public int add(Menu menu) {
        menuMapper.insert(menu);
        return 1;
    }

    public int update(Menu menu) {
        menuMapper.updateById(menu);
        return 1;
    }

    public List<Menu> list() {
        return menuMapper.selectList(null);
    }

    public Menu getById(Integer id) {
        return menuMapper.selectById(id);
    }

    public List<String> listCategories() {
        return menuMapper.selectDistinctCategories();
    }

    public int delete(Integer id) {
        menuMapper.deleteById(id);
        return 1;
    }

    public int batchUpdate(List<Menu> menus) {
        for (Menu menu : menus) {
            menuMapper.updateById(menu);
        }
        return 1;
    }
}

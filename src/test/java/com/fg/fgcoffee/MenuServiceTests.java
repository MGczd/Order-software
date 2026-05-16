package com.fg.fgcoffee;

import com.fg.fgcoffee.entity.Menu;
import com.fg.fgcoffee.service.MenuService;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@MapperScan("com.fg.fgcoffee.mapper")
public class MenuServiceTests {

    @Autowired
    private MenuService menuService;

    @Test
    public void testAdd() {
        Menu menu = new Menu();
        menu.setName("测试菜品");
        menu.setCategory("test");
        menu.setPrice(new BigDecimal("10.00"));
        menu.setDescription("单元测试添加菜品");
        menu.setStatus(1);
        int result = menuService.add(menu);
        assertEquals(1, result);
        assertNotNull(menu.getId());
    }

    @Test
    public void testList() {
        List<Menu> menus = menuService.list();
        assertNotNull(menus);
    }

    @Test
    public void testGetById() {
        Menu menu = new Menu();
        menu.setName("查询测试");
        menu.setCategory("test");
        menu.setPrice(new BigDecimal("15.00"));
        menu.setStatus(1);
        menuService.add(menu);

        Menu found = menuService.getById(menu.getId());
        assertNotNull(found);
        assertEquals("查询测试", found.getName());
    }

    @Test
    public void testUpdate() {
        Menu menu = new Menu();
        menu.setName("更新前");
        menu.setCategory("test");
        menu.setPrice(new BigDecimal("20.00"));
        menu.setStatus(1);
        menuService.add(menu);

        menu.setName("更新后");
        menu.setPrice(new BigDecimal("25.00"));
        int result = menuService.update(menu);
        assertEquals(1, result);

        Menu updated = menuService.getById(menu.getId());
        assertEquals("更新后", updated.getName());
        assertEquals(new BigDecimal("25.00"), updated.getPrice());
    }
}

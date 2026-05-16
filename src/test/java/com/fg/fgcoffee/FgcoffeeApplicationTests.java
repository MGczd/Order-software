package com.fg.fgcoffee;

import com.fg.fgcoffee.entity.User;
import com.fg.fgcoffee.mapper.UserMapper;
import com.fg.fgcoffee.service.UserService;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@MapperScan("com.fg.fgcoffee.mapper")
public class FgcoffeeApplicationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Test
    public void contextLoads() {
    }
}

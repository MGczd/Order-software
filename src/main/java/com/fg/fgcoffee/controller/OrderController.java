package com.fg.fgcoffee.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

//点菜控制器
@Controller
@RequestMapping("/api")
public class OrderController {
    @PostMapping("/order")
    public String order()
    {
        return "order success";
    }

}

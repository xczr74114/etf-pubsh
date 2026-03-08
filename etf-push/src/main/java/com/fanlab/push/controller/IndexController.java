package com.fanlab.push.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class IndexController {
    
    @GetMapping
    public String index() {
        return "ETF数据推送服务已启动";
    }
    
    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}

package org.huangge.userservice.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.huangge.commonmodule.entity.config.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping(value = "/user")
public class UserController {
    @Autowired
    private RedisTemplate redisTemplate;

    @GetMapping(value = "/login")
    public String login() {

        String token = JwtUtil.getToken("123456");
        redisTemplate.opsForValue().set("token:"+token, token,60, TimeUnit.MINUTES);
        System.out.println("token:"+token);
        return token;

    }

    @GetMapping(value = "/testSlowTime")
    public String testSlowTime() throws InterruptedException {

        TimeUnit.SECONDS.sleep(1L);
        return "shui 1 miao";

    }

    @GetMapping(value = "/errorException")
    public String errorException() {

        int i = 1 / 0;
        return "error";

    }

    @GetMapping(value = "/RedisHoot")
    public String downLevel(@RequestParam(value = "id",required = false) String id, @RequestParam(value = "name",required = false) String name,@RequestParam("shopCard") String shopCard ) {

        System.out.println("统计一次");
        return "热点限制情况" + id;

    }
}

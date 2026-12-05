package com.itheima;

import com.itheima.common.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

public class JwtUtilTest {

    @Test
    public void createToken() {
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("id", 1);
        dataMap.put("username", "admin");

        String token = JwtUtil.generateToken(dataMap);
        System.out.println(token);
    }

    @Test
    public void parseToken() {
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("id", 1);
        dataMap.put("username", "admin");

        // 先生成再解析（避免使用硬编码的 token 因过期导致 ExpiredJwtException）
        String token = JwtUtil.generateToken(dataMap);

        Claims claims = JwtUtil.parseToken(token);
        System.out.println(claims);
    }

    @Test
    public void createPermanentToken() {
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("id", 1);
        dataMap.put("username", "admin");

        // 不设置过期时间（无 exp），生成的 token 可长期用于接口调试
        String token = JwtUtil.generatePermanentToken(dataMap);
        System.out.println(token);
    }
}

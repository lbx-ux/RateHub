package com.lbx;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.lbx.model.dto.UserDTO;
import com.lbx.model.entity.User;
import com.lbx.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static com.lbx.common.constant.RedisConstants.LOGIN_TOKEN_KEY;
import static com.lbx.common.constant.RedisConstants.LOGIN_TOKEN_TTL;

@SpringBootTest
public class TokenGenerateTest {

    @Autowired
    private UserService userService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    void generateTokens() throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter("E:/tokens.txt"));

        // 模拟生成 1000 个用户及其 Token
        for (long i = 1; i <= 1000; i++) {
            UserDTO userDTO = new UserDTO();
            userDTO.setId(i); // 模拟用户 ID 从 1 到 1000
            userDTO.setNickName("user_" + i);

            // 生成随机 UUID Token
            String token = IdUtil.fastSimpleUUID();

            // 存入 Redis（保持与登录逻辑一致）
            stringRedisTemplate.opsForValue().set(
                    LOGIN_TOKEN_KEY + token,
                    JSONUtil.toJsonStr(userDTO),
                    LOGIN_TOKEN_TTL,
                    TimeUnit.MINUTES
            );

            // 写入本地文本文件（每行一个 Token）
            writer.write(token);
            writer.newLine();
        }
        writer.close();
        System.out.println("1000 个 Token 已成功生成并写入 E:/tokens.txt");
    }
}

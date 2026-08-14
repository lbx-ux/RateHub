package com.lbx.interceptor;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONUtil;
import com.lbx.common.constant.RedisConstants;
import com.lbx.model.dto.UserDTO;
import com.lbx.utils.UserHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Slf4j
public class RefreshTokenInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate stringRedisTemplate;

    public RefreshTokenInterceptor(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 1. 获取请求头中的 token
        String token = request.getHeader("authorization");
        if (StrUtil.isBlank(token)) {
            // 游客状态：用 IP 记录 UV，再放行
            recordUv(request, null);
            return true;
        }

        // 2. 基于 token 获取 Redis 中的用户 Map
        String key = RedisConstants.LOGIN_TOKEN_KEY + token;
        String userJson = stringRedisTemplate.opsForValue().get(key);

        // 3. 判断用户是否存在
        if (StrUtil.isBlank(userJson)) {
            // token 已失效或伪造：用 IP 记录 UV，再放行
            recordUv(request, null);
            return true;
        }

        // 4. 将查询到的数据转回 UserDTO 对象
        UserDTO userDTO = JSONUtil.toBean(userJson, UserDTO.class);

        // 5. 存在，保存用户信息到 UserHolder 线程上下文中
        UserHolder.saveUser(userDTO);

        // 6. 刷新 token 有效期
        stringRedisTemplate.expire(key, RedisConstants.LOGIN_TOKEN_TTL, TimeUnit.MINUTES);
        stringRedisTemplate.expire(RedisConstants.LOGIN_USER_KEY + userDTO.getId(), RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES);

        // 7. 已登录：用 userId 记录 UV，再放行
        recordUv(request, userDTO);
        return true;
    }

    /**
     * 记录 UV 到 Redis HyperLogLog
     * - 已登录用户：以 "usr:{userId}" 作为唯一访客标识（跨设备去重）
     * - 游客/token 失效：以 "ip:{clientIP}" 作为唯一访客标识
     *
     * @param request  HTTP 请求，用于获取客户端真实 IP
     * @param userDTO  已登录用户信息，为 null 则表示游客
     */
    private void recordUv(HttpServletRequest request, UserDTO userDTO) {
        try {
            // 确定访客标识
            String visitorId;
            if (userDTO != null) {
                visitorId = "usr:" + userDTO.getId();
            } else {
                // Hutool 会自动处理 X-Forwarded-For、X-Real-IP 等代理头，获取真实 IP
                visitorId = "ip:" + JakartaServletUtil.getClientIP(request);
            }

            // 生成今日 daily key，格式: uv:daily:20260814
            String dailyKey = RedisConstants.UV_DAILY_KEY
                    + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));

            // 写入 HyperLogLog，相同 visitorId 重复写入不会重复计数
            stringRedisTemplate.opsForHyperLogLog().add(dailyKey, visitorId);
        } catch (Exception e) {
            // UV 统计失败不能影响正常业务请求
            log.error("[UV] 记录 UV 失败", e);
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserHolder.removeUser();
    }
}

package org.lj.tails.service.Impl;

import lombok.extern.slf4j.Slf4j;
import org.lj.tails.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class TokenServiceImpl implements TokenService {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final long TOKEN_EXPIRE_HOURS = 1;
    private static final long RENEW_THRESHOLD_SECONDS = 30 * 60;

    @Override
    public void saveToken(String token, Integer userId, String username, String role, String roleType, Integer clazzId) {
        String key = "token:" + token;
        Map<String, Object> tokenInfo = new HashMap<>();
        tokenInfo.put("userId", userId);
        tokenInfo.put("username", username);
        tokenInfo.put("role", role);
        tokenInfo.put("roleType", roleType);
        tokenInfo.put("clazzId", clazzId);
        tokenInfo.put("createTime", System.currentTimeMillis());
        redisTemplate.opsForHash().putAll(key, tokenInfo);
        redisTemplate.expire(key, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
        log.info("Token已保存，用户：{}，角色：{}，角色类型：{}，班级ID：{}，过期时间：{}小时", username, role, roleType, clazzId, TOKEN_EXPIRE_HOURS);
    }

    @Override
    public boolean validateToken(String token) {
        String key = "token:" + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    @Override
    public void removeToken(String token) {
        String key = "token:" + token;
        redisTemplate.delete(key);
        log.info("Token已删除");
    }

    @Override
    public Integer getUserIdFromToken(String token) {
        String key = "token:" + token;
        Object userId = redisTemplate.opsForHash().get(key, "userId");
        return parseInteger(userId);
    }

    @Override
    public String getUsernameFromToken(String token) {
        String key = "token:" + token;
        Object username = redisTemplate.opsForHash().get(key, "username");
        return username != null ? username.toString() : null;
    }

    @Override
    public String getRoleFromToken(String token) {
        String key = "token:" + token;
        Object role = redisTemplate.opsForHash().get(key, "role");
        return role != null ? role.toString() : null;
    }

    @Override
    public String getRoleTypeFromToken(String token) {
        String key = "token:" + token;
        Object roleType = redisTemplate.opsForHash().get(key, "roleType");
        return roleType != null ? roleType.toString() : null;
    }

    @Override
    public Integer getClazzIdFromToken(String token) {
        String key = "token:" + token;
        Object clazzId = redisTemplate.opsForHash().get(key, "clazzId");
        return parseInteger(clazzId);
    }

    @Override
    public void refreshToken(String token) {
        String key = "token:" + token;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            redisTemplate.expire(key, TOKEN_EXPIRE_HOURS, TimeUnit.HOURS);
            log.info("Token已续签，新过期时间：{}小时", TOKEN_EXPIRE_HOURS);
        }
    }

    @Override
    public long getRemainingTime(String token) {
        String key = "token:" + token;
        Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
        return ttl != null ? ttl : -1;
    }

    @Override
    public boolean checkAndRenewToken(String token) {
        String key = "token:" + token;
        if (!Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            log.info("Token不存在或已过期");
            return false;
        }
        long remainingTime = getRemainingTime(token);
        if (remainingTime > 0 && remainingTime < RENEW_THRESHOLD_SECONDS) {
            refreshToken(token);
            log.info("Token剩余时间{}秒 < 30分钟，已自动续签", remainingTime);
        } else {
            log.debug("Token剩余时间{}秒，无需续签", remainingTime);
        }
        return true;
    }

    private Integer parseInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Long) {
            return ((Long) value).intValue();
        }
        if (value instanceof Integer) {
            return (Integer) value;
        }
        return Integer.valueOf(value.toString());
    }
}

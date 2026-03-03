package com.hotel.manage.user.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotel.manage.user.dao.mapper.DayIcopeMapper;
import com.hotel.manage.user.service.IcopeRangeCacheService;
import com.hotel.model.dto.IcopeRangeStat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@EnableScheduling
@Slf4j
public class IcopeRangeCacheServiceImpl implements IcopeRangeCacheService {

    private static final int[] DAYS = {30, 90, 180, 365};
    private static final String KEY_PREFIX = "icope:range:";

    private final DayIcopeMapper dayIcopeMapper;
    private final StringRedisTemplate redisTemplate;
    private final RedissonClient redissonClient;
    private final ObjectMapper objectMapper;

    @Override
    public IcopeRangeStat getRangeStat(int days) {
        int normalizedDays = normalizeDays(days);
        String key = KEY_PREFIX + normalizedDays;

        // 1. 先读 Redis
        String json = redisTemplate.opsForValue().get(key);
        if (json != null) {
            return deserialize(json);
        }

        // 2. Redis 没有 → 用 Redisson 锁兜底
        return computeWithLock(normalizedDays);
    }

    @Override
    public void refreshAllSafely() {
        RLock lock = redissonClient.getLock("icope:range:weekly:lock");
        boolean locked = false;
        try {
            locked = lock.tryLock(5, TimeUnit.SECONDS);
            if (!locked) {
                return;
            }
            doRefreshAll();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }

    private int normalizeDays(int days) {
        int closest = DAYS[0];
        int minDiff = Math.abs(days - closest);
        for (int d : DAYS) {
            int diff = Math.abs(days - d);
            if (diff < minDiff) {
                minDiff = diff;
                closest = d;
            }
        }
        return closest;
    }

    /**
     * 带分布式锁的兜底计算
     */
    private IcopeRangeStat computeWithLock(int days) {
        String key = KEY_PREFIX + days;
        String lockKey = key + ":lock";

        RLock lock = redissonClient.getLock(lockKey);

        try {
            if (lock.tryLock(10, TimeUnit.SECONDS)) {
                try {
                    // 双重检查
                    String json = redisTemplate.opsForValue().get(key);
                    if (json != null) {
                        return deserialize(json);
                    }
                    // 查 DB
                    IcopeRangeStat stat = dayIcopeMapper.selectRangeMinMax(days);
                    if (stat != null) {
                        save(days, stat);
                    }
                    return stat;
                } finally {
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // 没拿到锁，兜底再读一次
        String json = redisTemplate.opsForValue().get(key);
        if (json != null) {
            return deserialize(json);
        }
        // 极端兜底
        return dayIcopeMapper.selectRangeMinMax(days);
    }

    private void doRefreshAll() {
        for (int days : DAYS) {
            IcopeRangeStat stat = dayIcopeMapper.selectRangeMinMax(days);
            if (stat != null) {
                save(days, stat);
            }
        }
    }

    private void save(int days, IcopeRangeStat stat) {
        try {
            redisTemplate.opsForValue().set(
                    KEY_PREFIX + days,
                    objectMapper.writeValueAsString(stat)
            );
        } catch (Exception ignored) {
        }
    }

    private IcopeRangeStat deserialize(String json) {
        try {
            return objectMapper.readValue(json, IcopeRangeStat.class);
        } catch (Exception e) {
            return null;
        }
    }

    @Scheduled(cron = "0 0 3 ? * MON")
    public void refreshWeekly() {
        refreshAllSafely();
    }

}

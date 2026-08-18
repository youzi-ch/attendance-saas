package com.example.attendancesaas.common;

import cn.hutool.core.util.StrUtil;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 轻量级登录/注册限流：按 IP+手机号 计数，超过阈值在窗口内拒绝。
 * 生产环境建议替换为 Redis + 滑动窗口（NFR-03）。
 */
public class LoginRateLimiter {

    private static final int LIMIT = 5;          // 5 次
    private static final long WINDOW_MILLIS = 60_000L; // 每 60s

    private static final Map<String, AtomicInteger> COUNTERS = new ConcurrentHashMap<>();
    private static final Map<String, Long> FIRST_HIT = new ConcurrentHashMap<>();

    /**
     * @return true 表示允许本次请求；false 表示触发限流
     */
    public static synchronized boolean tryAcquire(String key) {
        if (StrUtil.isBlank(key)) {
            return true;
        }
        long now = System.currentTimeMillis();
        Long first = FIRST_HIT.get(key);
        if (first == null || now - first > WINDOW_MILLIS) {
            FIRST_HIT.put(key, now);
            COUNTERS.put(key, new AtomicInteger(1));
            return true;
        }
        int count = COUNTERS.get(key).incrementAndGet();
        return count <= LIMIT;
    }
}

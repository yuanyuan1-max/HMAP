package com.hmap.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 反限速服务
 */
@Service
public class AntiRateLimitService {
    
    @Autowired
    private RestTemplate restTemplate;
    
    // 缓存成功的登录信息，避免重复调用外部API
    private final Map<String, Map<String, Object>> loginCache = new ConcurrentHashMap<>();
    
    // 请求计数器，用于控制请求频率
    private final Map<String, Long> requestCounters = new ConcurrentHashMap<>();
    
    // 配置参数
    @Value("${hmap.anti-rate-limit.cache-expire-time:300000}")
    private long cacheExpireTime;
    
    @Value("${hmap.anti-rate-limit.max-retry-attempts:-1}")
    private int maxRetryAttempts;
    
    @Value("${hmap.anti-rate-limit.base-delay:500}")
    private long baseDelay;
    
    @Value("${hmap.anti-rate-limit.max-requests-per-minute:-1}")
    private int maxRequestsPerMinute;
    
    @Value("${hmap.anti-rate-limit.random-delay-min:50}")
    private int randomDelayMin;
    
    @Value("${hmap.anti-rate-limit.random-delay-max:200}")
    private int randomDelayMax;
    
    /**
     * 调用外部API进行登录验证（带反限速策略）
     */
    public Map<String, Object> callExternalLoginAPI(String userNumber, String password) {
        String cacheKey = userNumber + ":" + password;
        
        // 检查缓存
        Map<String, Object> cachedResult = getCachedResult(cacheKey);
        if (cachedResult != null) {
            return cachedResult;
        }
        
        // 控制请求频率
        controlRequestFrequency();
        
        // 重试机制（支持无限重试）
        int attempt = 1;
        while (true) {
            try {
                Map<String, Object> result = performLoginRequest(userNumber, password);
                
                // 成功则缓存结果
                cacheResult(cacheKey, result);
                return result;
                
            } catch (RestClientException e) {
                // 如果设置了最大重试次数且已达到，则抛出异常
                if (maxRetryAttempts > 0 && attempt >= maxRetryAttempts) {
                    throw e;
                }
                
                // 指数退避延迟，但限制最大延迟时间
                long delay = Math.min(baseDelay * (1L << Math.min(attempt - 1, 10)), 30000); // 最大30秒
                delay += ThreadLocalRandom.current().nextLong(500);
                
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("请求被中断", ie);
                }
                
                attempt++;
            }
        }
    }
    
    /**
     * 执行登录请求
     */
    private Map<String, Object> performLoginRequest(String userNumber, String password) {
        String url = "https://work.greathiit.com/api/user/loginWai";
        
        Map<String, Object> body = new HashMap<>();
        body.put("userNumber", userNumber);
        body.put("password", password);
        body.put("autoLogin", true);
        body.put("provider", "account");
        
        // 创建请求头
        HttpHeaders headers = createAntiDetectionHeaders();
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        
        // 发送请求
        ResponseEntity<Map> response = restTemplate.exchange(
            url, 
            HttpMethod.POST, 
            request, 
            Map.class
        );
        
        return response.getBody();
    }
    
    /**
     * 创建反检测请求头
     */
    private HttpHeaders createAntiDetectionHeaders() {
        HttpHeaders headers = new HttpHeaders();
        
        // 随机User-Agent
        String[] userAgents = {
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/92.0.4515.107 Safari/537.36",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:89.0) Gecko/20100101 Firefox/89.0",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36"
        };
        headers.set("User-Agent", userAgents[ThreadLocalRandom.current().nextInt(userAgents.length)]);
        
        // 随机IP
        String[] fakeIPs = {
            "192.168.1." + (100 + ThreadLocalRandom.current().nextInt(50)),
            "10.0.0." + (100 + ThreadLocalRandom.current().nextInt(50)),
            "172.16.0." + (100 + ThreadLocalRandom.current().nextInt(50))
        };
        headers.set("X-Forwarded-For", fakeIPs[ThreadLocalRandom.current().nextInt(fakeIPs.length)]);
        headers.set("X-Real-IP", fakeIPs[ThreadLocalRandom.current().nextInt(fakeIPs.length)]);
        
        // 其他反检测头
        headers.set("Accept", "application/json, text/plain, */*");
        headers.set("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8");
        headers.set("Accept-Encoding", "gzip, deflate, br");
        headers.set("Connection", "keep-alive");
        headers.set("Cache-Control", "no-cache");
        headers.set("Pragma", "no-cache");
        headers.set("Referer", "https://work.greathiit.com/");
        headers.set("Origin", "https://work.greathiit.com");
        
        return headers;
    }
    
    /**
     * 控制请求频率
     */
    private void controlRequestFrequency() {
        // 如果设置了每分钟限制，则进行频率控制
        if (maxRequestsPerMinute > 0) {
            String currentMinute = String.valueOf(System.currentTimeMillis() / 60000);
            Long count = requestCounters.getOrDefault(currentMinute, 0L);
            
            // 每分钟最多请求次数
            if (count >= maxRequestsPerMinute) {
                try {
                    Thread.sleep(6000); // 等待6秒
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            
            requestCounters.put(currentMinute, count + 1);
        }
        
        // 随机延迟（减少延迟时间以适应高并发）
        try {
            Thread.sleep(randomDelayMin + ThreadLocalRandom.current().nextInt(randomDelayMax - randomDelayMin));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * 获取缓存结果
     */
    private Map<String, Object> getCachedResult(String cacheKey) {
        Map<String, Object> cached = loginCache.get(cacheKey);
        if (cached != null) {
            Long timestamp = (Long) cached.get("_timestamp");
            if (System.currentTimeMillis() - timestamp < cacheExpireTime) {
                // 移除时间戳字段
                Map<String, Object> result = new HashMap<>(cached);
                result.remove("_timestamp");
                return result;
            } else {
                // 缓存过期，移除
                loginCache.remove(cacheKey);
            }
        }
        return null;
    }
    
    /**
     * 缓存结果
     */
    private void cacheResult(String cacheKey, Map<String, Object> result) {
        Map<String, Object> cached = new HashMap<>(result);
        cached.put("_timestamp", System.currentTimeMillis());
        loginCache.put(cacheKey, cached);
    }
    
    /**
     * 清理过期缓存
     */
    public void cleanExpiredCache() {
        long currentTime = System.currentTimeMillis();
        loginCache.entrySet().removeIf(entry -> {
            Map<String, Object> value = entry.getValue();
            Long timestamp = (Long) value.get("_timestamp");
            return timestamp != null && currentTime - timestamp >= cacheExpireTime;
        });
    }
}

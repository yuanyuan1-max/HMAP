package com.hmap.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.client.config.RequestConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Web配置类
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源访问
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");
        
        registry.addResourceHandler("/downloads/**")
                .addResourceLocations("file:downloads/");
    }
    
    /**
     * 配置RestTemplate Bean - 增强版，支持反限速策略
     */
    @Bean
    public RestTemplate restTemplate() {
        // 创建连接池管理器（针对400人并发优化）
        PoolingHttpClientConnectionManager connectionManager = new PoolingHttpClientConnectionManager();
        connectionManager.setMaxTotal(500); // 最大连接数（支持400人并发）
        connectionManager.setDefaultMaxPerRoute(100); // 每个路由的最大连接数
        
        // 配置请求参数（针对高并发优化）
        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(5000) // 连接超时（减少到5秒）
                .setSocketTimeout(15000)  // 读取超时（减少到15秒）
                .setConnectionRequestTimeout(2000) // 从连接池获取连接的超时（减少到2秒）
                .build();
        
        // 创建HttpClient
        CloseableHttpClient httpClient = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                .build();
        
        // 创建RestTemplate
        RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory(httpClient));
        
        // 添加拦截器
        List<ClientHttpRequestInterceptor> interceptors = new ArrayList<>();
        interceptors.add(new AntiRateLimitInterceptor());
        restTemplate.setInterceptors(interceptors);
        
        return restTemplate;
    }
    
    /**
     * 反限速拦截器
     */
    private static class AntiRateLimitInterceptor implements ClientHttpRequestInterceptor {
        private static final Random random = new Random();
        private static final String[] USER_AGENTS = {
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/92.0.4515.107 Safari/537.36",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:89.0) Gecko/20100101 Firefox/89.0",
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:90.0) Gecko/20100101 Firefox/90.0",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36",
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/14.1.1 Safari/605.1.15"
        };
        
        private static final String[] X_FORWARDED_FOR_IPS = {
            "192.168.1.100", "192.168.1.101", "192.168.1.102", "192.168.1.103", "192.168.1.104",
            "10.0.0.100", "10.0.0.101", "10.0.0.102", "10.0.0.103", "10.0.0.104",
            "172.16.0.100", "172.16.0.101", "172.16.0.102", "172.16.0.103", "172.16.0.104"
        };
        
        @Override
        public org.springframework.http.client.ClientHttpResponse intercept(
                org.springframework.http.HttpRequest request, 
                byte[] body, 
                ClientHttpRequestExecution execution) throws java.io.IOException {
            
            // 随机User-Agent
            String userAgent = USER_AGENTS[random.nextInt(USER_AGENTS.length)];
            request.getHeaders().set(HttpHeaders.USER_AGENT, userAgent);
            
            // 随机X-Forwarded-For IP
            String fakeIp = X_FORWARDED_FOR_IPS[random.nextInt(X_FORWARDED_FOR_IPS.length)];
            request.getHeaders().set("X-Forwarded-For", fakeIp);
            request.getHeaders().set("X-Real-IP", fakeIp);
            
            // 添加其他反检测头
            request.getHeaders().set("Accept", "application/json, text/plain, */*");
            request.getHeaders().set("Accept-Language", "zh-CN,zh;q=0.9,en;q=0.8");
            request.getHeaders().set("Accept-Encoding", "gzip, deflate, br");
            request.getHeaders().set("Connection", "keep-alive");
            request.getHeaders().set("Cache-Control", "no-cache");
            request.getHeaders().set("Pragma", "no-cache");
            
            // 随机延迟（50-150ms，减少延迟以适应高并发）
            try {
                Thread.sleep(50 + random.nextInt(100));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            return execution.execute(request, body);
        }
    }
}

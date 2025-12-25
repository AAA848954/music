package com.example.musicrecommend.config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RagflowConfig {

    // 从配置文件读取 ragflow 基础信息
    @Value("${ragflow.url}")
    private String ragflowUrl;

    @Value("${ragflow.api-key}")
    private String ragflowApiKey;

    @Value("${ragflow.agent-id}")
    private String ragflowAgentId;

    // 提供 RestTemplate 用于发送 HTTP 请求
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    // Getter 方法（供控制器使用）
    public String getRagflowUrl() {
        return ragflowUrl;
    }

    public String getRagflowApiKey() {
        return ragflowApiKey;
    }

    public String getRagflowAgentId() {
        return ragflowAgentId;
    }
}

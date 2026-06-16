package com.unicom.campus.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * DeepSeek API 配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "deepseek")
public class DeepSeekProperties {

    /** API Key */
    private String apiKey;

    /** API 地址（兼容 OpenAI 格式） */
    private String apiUrl;

    /** 模型名称 */
    private String model;

    /** 最大 token 数 */
    private Integer maxTokens;

    /** 温度 */
    private Double temperature;
}

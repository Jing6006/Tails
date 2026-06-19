package org.lj.tails.config;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Configuration
public class AiModelConfig {

    @Value("${ai.models.deepseek.api-key:}")
    private String deepseekApiKey;
    @Value("${ai.models.deepseek.api-url:}")
    private String deepseekApiUrl;
    @Value("${ai.models.deepseek.model:deepseek-chat}")
    private String deepseekModel;
    @Value("${ai.models.deepseek.name:DeepSeek}")
    private String deepseekName;

    @Value("${ai.models.xiaomi.api-key:}")
    private String xiaomiApiKey;
    @Value("${ai.models.xiaomi.api-url:}")
    private String xiaomiApiUrl;
    @Value("${ai.models.xiaomi.model:mimo-v2-pro}")
    private String xiaomiModel;
    @Value("${ai.models.xiaomi.name:小米 MiMo}")
    private String xiaomiName;

    @Bean
    public Map<String, ModelProperties> aiModels() {
        log.info("AI配置加载 - deepseek: name={}, model={}, url={}, key={}...",
                deepseekName, deepseekModel, deepseekApiUrl,
                deepseekApiKey != null && deepseekApiKey.length() > 8 ? deepseekApiKey.substring(0, 8) : deepseekApiKey);
        log.info("AI配置加载 - xiaomi: name={}, model={}, url={}, key={}..., keyEmpty={}",
                xiaomiName, xiaomiModel, xiaomiApiUrl,
                xiaomiApiKey != null && xiaomiApiKey.length() > 8 ? xiaomiApiKey.substring(0, 8) : xiaomiApiKey,
                xiaomiApiKey == null || xiaomiApiKey.isEmpty());

        Map<String, ModelProperties> models = new LinkedHashMap<>();

        ModelProperties deepseek = new ModelProperties();
        deepseek.setName(deepseekName);
        deepseek.setModel(deepseekModel);
        deepseek.setApiUrl(deepseekApiUrl);
        deepseek.setApiKey(deepseekApiKey);
        models.put("deepseek", deepseek);

        if (xiaomiApiKey != null && !xiaomiApiKey.isEmpty()) {
            ModelProperties xiaomi = new ModelProperties();
            xiaomi.setName(xiaomiName);
            xiaomi.setModel(xiaomiModel);
            xiaomi.setApiUrl(xiaomiApiUrl);
            xiaomi.setApiKey(xiaomiApiKey);
            models.put("xiaomi", xiaomi);
            log.info("小米模型已加载到模型列表");
        } else {
            log.warn("小米模型未加载 - API Key 为空，请检查 application-dev.yml 中 ai.models.xiaomi.api-key 配置");
        }

        log.info("可用模型列表: {}", models.keySet());
        return models;
    }

    @Data
    public static class ModelProperties {
        private String name;
        private String model;
        private String apiUrl;
        private String apiKey;
    }
}

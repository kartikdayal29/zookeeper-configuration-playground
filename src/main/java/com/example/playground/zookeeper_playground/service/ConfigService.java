package com.example.playground.zookeeper_playground.service;

import com.example.playground.zookeeper_playground.config.InMemoryConfig;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ConfigService {

    private final InMemoryConfig inMemoryConfig;

    public ConfigService(InMemoryConfig inMemoryConfig) {
        this.inMemoryConfig = inMemoryConfig;
    }

    public Map<String, String> getAppConfig() {
        return inMemoryConfig.getConfigs();
    }

    public String getConfig(String configName) {
        return inMemoryConfig.getConfig(configName);
    }
}

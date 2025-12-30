package com.example.playground.zookeeper_playground.config;

import com.example.playground.zookeeper_playground.config.listener.ConfigUpdateListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryConfig implements ConfigUpdateListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(InMemoryConfig.class);
    private final Map<String, String> configMap = new ConcurrentHashMap<>();

    public Map<String, String> getConfigs() {
        LOGGER.info("Get all app config");
        return new ConcurrentHashMap<>(configMap);
    }

    public String getConfig(String configName) {
        LOGGER.info("Get value for config={}", configName);
        return configMap.get(configName);
    }

    @Override
    public void updateConfig(String config) {
        LOGGER.info("Reload configuration values");
        parseAndUpdateConfig(config);
    }

    private void parseAndUpdateConfig(String config) {
        if (config == null || config.isEmpty()) {
            configMap.clear();
            return;
        }
        LOGGER.info("Configuration received {}", config);
        String[] lines = config.split("\n");
        Set<String> configKeys = new HashSet<>();
        for (String line: lines) {
            String[] tokens = line.split("=", 2);
            String name = tokens[0];
            String value = tokens[1];
            configKeys.add(name);
            configMap.put(name, value);
        }
        configMap.keySet().removeIf(key -> !configKeys.contains(key));
    }
}

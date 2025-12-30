package com.example.playground.zookeeper_playground.controller;

import com.example.playground.zookeeper_playground.service.ConfigService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/v1/configs")
public class ConfigController {

    private final ConfigService configService;

    public ConfigController(ConfigService configService) {
        this.configService = configService;
    }

    @GetMapping
    public Map<String, String> getAppConfig() {
        return configService.getAppConfig();
    }

    @GetMapping("/{configName}")
    public String getConfig(@PathVariable String configName) {
        return configService.getConfig(configName);
    }
}

package com.example.playground.zookeeper_playground.config;

import org.apache.zookeeper.KeeperException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class AppConfig {

    @Bean
    public ZookeeperConfigWatcher zookeeperConfigWatcher(ZookeeperProperties zookeeperProperties, InMemoryConfig inMemoryConfig) throws IOException, InterruptedException, KeeperException {
        return new ZookeeperConfigWatcher(
                zookeeperProperties.getConnectionUrl(),
                zookeeperProperties.getSessionTimeout(),
                zookeeperProperties.getConfigPath(),
                zookeeperProperties.getServersPath(),
                inMemoryConfig
        );
    }
}

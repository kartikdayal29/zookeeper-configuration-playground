package com.example.playground.zookeeper_playground.hooks;

import com.example.playground.zookeeper_playground.config.ZookeeperConfigWatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class ZookeeperShutdownHook {

    private static final Logger LOGGER = LoggerFactory.getLogger(ZookeeperShutdownHook.class);
    private final ZookeeperConfigWatcher zookeeperConfigWatcher;

    public ZookeeperShutdownHook(ZookeeperConfigWatcher zookeeperConfigWatcher) {
        this.zookeeperConfigWatcher = zookeeperConfigWatcher;
    }

    @EventListener(ContextClosedEvent.class)
    public void shutdown() {
        LOGGER.info("Cleaning up zookeeper resources...");
        if (zookeeperConfigWatcher.isConnected()) {
            zookeeperConfigWatcher.close();
        }
    }
}

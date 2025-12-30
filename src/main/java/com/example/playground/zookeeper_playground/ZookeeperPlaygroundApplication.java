package com.example.playground.zookeeper_playground;

import com.example.playground.zookeeper_playground.config.ApplicationMetadataHolder;
import com.example.playground.zookeeper_playground.config.ZookeeperConfigWatcher;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class ZookeeperPlaygroundApplication {

	public static void main(String[] args) {
		ConfigurableApplicationContext applicationContext = SpringApplication.run(ZookeeperPlaygroundApplication.class, args);
		registerInstance(applicationContext);
	}

	private static void registerInstance(ConfigurableApplicationContext applicationContext) {
		ZookeeperConfigWatcher zookeeperConfigWatcher = applicationContext.getBean(ZookeeperConfigWatcher.class);
		ApplicationMetadataHolder applicationMetadataHolder = applicationContext.getBean(ApplicationMetadataHolder.class);
		zookeeperConfigWatcher.registerInstance(applicationMetadataHolder.getServerId(), applicationMetadataHolder.getHost() + ":" + applicationMetadataHolder.getPort());
	}
}

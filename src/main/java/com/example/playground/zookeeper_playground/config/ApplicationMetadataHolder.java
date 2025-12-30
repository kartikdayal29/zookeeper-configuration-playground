package com.example.playground.zookeeper_playground.config;

import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.net.Inet4Address;
import java.net.UnknownHostException;
import java.util.UUID;

@Component
public class ApplicationMetadataHolder {

    private final String serverId;
    private final String host;
    private final int port;

    public ApplicationMetadataHolder(Environment environment) throws UnknownHostException {
        this.serverId = UUID.randomUUID().toString();
        this.host = Inet4Address.getLocalHost().getHostAddress();
        this.port = Integer.parseInt(environment.getProperty("server.port", String.valueOf(8080)));
    }

    public String getServerId() {
        return serverId;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}

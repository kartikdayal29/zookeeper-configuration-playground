package com.example.playground.zookeeper_playground.config;

import com.example.playground.zookeeper_playground.config.listener.ConfigUpdateListener;
import org.apache.zookeeper.*;
import org.apache.zookeeper.data.Stat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class ZookeeperConfigWatcher implements Watcher, AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(ZookeeperConfigWatcher.class);
    private final String configPath;
    private final String serversPath;
    private final ZooKeeper zookeeper;
    private final CountDownLatch connectionSignal = new CountDownLatch(1); // Zookeeper connection is ASYNC and happens in background. Make sure app is connected to zookeeper before loading config
    private boolean isConnected = false;
    private final List<ConfigUpdateListener> listeners = new ArrayList<>();

    public ZookeeperConfigWatcher(String connectUrl, Integer sessionTimeout, String configPath, String serversPath, ConfigUpdateListener... configListeners) throws IOException, InterruptedException, KeeperException {
        this.configPath = configPath;
        this.serversPath = serversPath;
        this.zookeeper = new ZooKeeper(connectUrl, sessionTimeout, this); //ASYNC connection
        boolean connected = connectionSignal.await(10, TimeUnit.SECONDS); //causes current thread to wait until latch counts down to 0
        if (!connected) {
            throw new IOException("Failed to connect to zookeeper in 10 seconds");
        }
        //register listeners
        listeners.addAll(Arrays.asList(configListeners));

        //create paths if not exist
        createPathIfNotExists(configPath);
        createPathIfNotExists(serversPath);

        //initialize config watcher
        loadConfiguration();
    }

    private void createPathIfNotExists(String path) throws InterruptedException, KeeperException {
        Stat stat = zookeeper.exists(path, false);
        if (stat == null) {
            createParentPaths();
            String created = createZNode(path, "".getBytes(), CreateMode.PERSISTENT);
            LOGGER.info("Created path={}", created);
        }
    }

    public void registerInstance(String instanceId, String data) {
        try {
            String path = this.serversPath + "/" + instanceId;
            createZNode(path, data.getBytes(), CreateMode.EPHEMERAL);
            LOGGER.info("Server registration successful {}", instanceId);
        } catch (Exception ex) {
            LOGGER.error("Error registering server instance id {} with data {}", instanceId, data);
        }
    }

    public String createZNode(String path, byte[] data, CreateMode mode) throws KeeperException, InterruptedException {
        return zookeeper.create(path, data, ZooDefs.Ids.OPEN_ACL_UNSAFE, mode);
    }

    private void createParentPaths() throws InterruptedException, KeeperException {
        StringBuilder currentPath = new StringBuilder();
        String[] components = configPath.split("/");
        for (int i = 1; i < components.length - 1; i++) {
            currentPath.append("/").append(components[i]);
            Stat stat = zookeeper.exists(currentPath.toString(), null);
            if (stat == null) {
                createZNode(currentPath.toString(), new byte[0], CreateMode.PERSISTENT);
            }
        }
    }

    @Override
    public void close() {
        if (zookeeper != null) {
            try {
                zookeeper.close();
            } catch(Exception ex) {
                LOGGER.error("Exception while closing zookeeper connection", ex);
            }
        }
    }

    /*
        This method is invoked when there is a change in zookeeper. Connection
     */
    @Override
    public void process(WatchedEvent event) {
        if (event.getType() == Event.EventType.None) { // connection or session-level event, no z-node involved
            //check state of zookeeper connection
            handleConnection(event.getState());
        } else if (event.getType() == Event.EventType.NodeDataChanged) {
            //handle change in ZNode data
            loadConfiguration();
        }
    }

    private void loadConfiguration() {
        LOGGER.info("Update app config...");
        try {
            byte[] data = zookeeper.getData(configPath, this, null); //Register as watcher
            String config = new String(data);
            for (ConfigUpdateListener listener : listeners) {
                listener.updateConfig(config);
            }
        } catch (InterruptedException | KeeperException exception) {
            LOGGER.error("Error occurred while loading configuration");
        }
    }

    private void handleConnection(Event.KeeperState keeperState) {
        if (keeperState != null) {
            switch (keeperState) {
                case SyncConnected: //happens once after ```new ZooKeeper(...)```
                    LOGGER.info("Connection established...");
                    this.connectionSignal.countDown(); //count down to notify waiting thread
                    this.isConnected = true;
                    break;
                case Disconnected: //temporary network disconnect, zookeeper will retry connection, session is still valid
                    LOGGER.info("Disconnected from zookeeper...");
                    this.isConnected = false;
                    break;
                case Expired:
                    LOGGER.info("Session is dead. All watches lost");
                    this.isConnected = false;
                    break;
                default:
                    LOGGER.warn("KeeperState is unknown!");
            }
        }
    }

    public boolean isConnected() {
        return isConnected;
    }

    public void addListener(ConfigUpdateListener listener) {
        listeners.add(listener);
    }
}

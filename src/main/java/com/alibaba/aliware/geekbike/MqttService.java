package com.alibaba.aliware.geekbike;

import com.alibaba.aliware.geekbike.acc.BaseAccHandler;
import com.alibaba.aliware.geekbike.acc.CustomAccHandler;
import com.alibaba.aliware.geekbike.yaw.BaseYawHandler;
import com.alibaba.aliware.geekbike.yaw.CustomYawHandler;
import io.moquette.interception.InterceptHandler;
import io.moquette.server.Server;
import io.moquette.server.config.ClasspathResourceLoader;
import io.moquette.server.config.IConfig;
import io.moquette.server.config.IResourceLoader;
import io.moquette.server.config.ResourceLoaderConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.SmartLifecycle;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * MQTT 服务.
 *
 * @author 奥陌
 */
@Service
public class MqttService implements SmartLifecycle {

    private static final Logger log = LoggerFactory.getLogger(MqttService.class);

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private boolean running;

    private Server moquetteServer;
    private BaseAccHandler accHandler;
    private BaseYawHandler yawHandler;

    @PostConstruct
    public void init() {
        this.moquetteServer = new Server();
        this.accHandler = new CustomAccHandler(this.messagingTemplate);
        this.yawHandler = new CustomYawHandler(this.messagingTemplate);
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public int getPhase() {
        return 0;
    }

    @Override
    public void start() {
        log.info("Start MQTT Service...");
        try {
            IResourceLoader resourceLoader = new ClasspathResourceLoader();
            IConfig config = new ResourceLoaderConfig(resourceLoader);

            List<InterceptHandler> handlers = new ArrayList<>();
            handlers.add(this.accHandler);
            handlers.add(this.yawHandler);

            this.moquetteServer.startServer(config, handlers);
            this.running = true;
        } catch (IOException e) {
            throw new MqttException("Failed to start MQTT service.", e);
        }
    }

    @Override
    public void stop(Runnable runnable) {
        this.stop();
        runnable.run();
    }

    @Override
    public void stop() {
        log.info("Stop MQTT Service...");
        if (this.running) {
            this.accHandler.stop();
            this.yawHandler.stop();
            this.moquetteServer.stopServer();
            this.running = false;
        }
    }

    @Override
    public boolean isRunning() {
        return this.running;
    }

}

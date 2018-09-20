package com.alibaba.aliware.geekbike.acc;

import com.coreoz.wisp.Scheduler;
import com.coreoz.wisp.schedule.Schedules;
import io.moquette.interception.AbstractInterceptHandler;
import io.moquette.interception.messages.InterceptPublishMessage;
import org.jboss.aerogear.security.otp.Totp;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Duration;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * 基础加速度处理器.
 *
 * @author 奥陌
 */
public abstract class BaseAccHandler extends AbstractInterceptHandler implements AccHandler {

    private static final Logger log = LoggerFactory.getLogger(BaseAccHandler.class);

    /**
     * 发送数据的冷却时间.
     */
    private static final int INTERVAL = 500;

    /**
     * 调度器.
     */
    private Scheduler scheduler = new Scheduler();

    /**
     * MQTT 加速度主题.
     */
    private static final String MQTT_ACC_TOPIC = "/mqtt/acc";

    /**
     * Websocket 加速度主题.
     */
    private static final String WEBSOCKET_ACC_TOPIC = "/ws/acc";

    /**
     * 密钥.
     */
    private static final String SECRET = "XO4NPY4Z3SDM6Y3B";

    /**
     * TOTP 校验器.
     */
    private static final Totp TOTP = new Totp(SECRET);

    /**
     * 消息模板.
     */
    private SimpMessagingTemplate messagingTemplate;

    BaseAccHandler(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;

        this.scheduler.schedule(
            this::send,
            Schedules.fixedDelaySchedule(Duration.ofMillis(INTERVAL)));
    }

    @Override
    public String getID() {
        return "acc-handler";
    }

    @Override
    public void onPublish(InterceptPublishMessage msg) {
        String topic = msg.getTopicName();
        String token = msg.getPayload().toString(UTF_8);
        if (MQTT_ACC_TOPIC.equals(topic)) {
            log.debug("acc token={}", token);
            if (TOTP.verify(token)) {
                this.onReceive();
                this.onSend();
            }
        }
    }

    protected void send() {
        AccControl control = this.onSend();
        if (control != null) {
            this.messagingTemplate.convertAndSend(WEBSOCKET_ACC_TOPIC, control.name());
        }
    }

    public void stop() {
        this.scheduler.gracefullyShutdown();
        this.onStop();
    }

}

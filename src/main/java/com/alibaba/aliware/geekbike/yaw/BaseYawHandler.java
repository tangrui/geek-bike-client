package com.alibaba.aliware.geekbike.yaw;

import com.alibaba.fastjson.JSONArray;
import io.moquette.interception.AbstractInterceptHandler;
import io.moquette.interception.messages.InterceptPublishMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;

import static java.nio.charset.StandardCharsets.UTF_8;

/**
 * 基础偏航处理器.
 *
 * @author 奥陌
 */
public abstract class BaseYawHandler extends AbstractInterceptHandler implements YawHandler {

    private static final Logger log = LoggerFactory.getLogger(BaseYawHandler.class);

    /**
     * MQTT 偏航主题.
     */
    private static final String MQTT_YAW_TOPIC = "/mqtt/yaw";

    /**
     * Websocket 偏航主题.
     */
    private static final String WEBSOCKET_YAW_TOPIC = "/ws/yaw";

    /**
     * 偏航数据数组长度.
     */
    private static final int YAW_ARRAY_LENGTH = 3;

    /**
     * 消息模板.
     */
    private SimpMessagingTemplate messagingTemplate;

    BaseYawHandler(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public String getID() {
        return "yaw-handler";
    }

    @Override
    public void onPublish(InterceptPublishMessage msg) {
        String topic = msg.getTopicName();
        String payload = msg.getPayload().toString(UTF_8);
        if (MQTT_YAW_TOPIC.equals(topic)) {
            List<Double> angles = JSONArray.parseArray(payload, Double.class);
            if (angles.size() != YAW_ARRAY_LENGTH) {
                log.warn("Invalid yaw array length {}.", angles.size());
                return;
            }
            log.debug("angles={}", angles);
            this.onReceive(angles.get(0), angles.get(1), angles.get(2));
            this.send();
        }
    }

    protected void send() {
        YawControl control = this.onSend();
        if (control != null) {
            this.messagingTemplate.convertAndSend(WEBSOCKET_YAW_TOPIC, control.name());
        }
    }

    public void stop() {
        this.onStop();
    }

}

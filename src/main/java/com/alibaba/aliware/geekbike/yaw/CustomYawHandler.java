package com.alibaba.aliware.geekbike.yaw;

import org.springframework.messaging.simp.SimpMessagingTemplate;

/**
 * 自定义偏航处理器.<p />
 *
 * 参赛选手仅需要提供此类型的方法实现.
 *
 * @author 奥陌
 */
public class CustomYawHandler extends BaseYawHandler {

    private static final double THRESHOLD = 15.0;
    private YawControl control = YawControl.AHEAD;

    public CustomYawHandler(SimpMessagingTemplate messagingTemplate) {
        super(messagingTemplate);
    }

    @Override
    public void onReceive(double x, double y, double z) {
        if (z > THRESHOLD) {
            this.control = YawControl.LEFT;
        } else if (z > -THRESHOLD) {
            this.control = YawControl.RIGHT;
        } else {
            this.control = YawControl.AHEAD;
        }
    }

    @Override
    public YawControl onSend() {
        return this.control;
    }

    @Override
    public void onStop() {

    }
}

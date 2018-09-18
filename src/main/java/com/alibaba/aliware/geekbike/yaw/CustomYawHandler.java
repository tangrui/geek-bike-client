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

    public CustomYawHandler(SimpMessagingTemplate messagingTemplate) {
        super(messagingTemplate);
    }

    @Override
    public void onReceive(double x, double y, double z) {
    }

    @Override
    public YawControl onSend() {
        return null;
    }


    @Override
    public void onStop() {
    }

}

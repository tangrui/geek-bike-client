package com.alibaba.aliware.geekbike.acc;

import org.jboss.aerogear.security.otp.Totp;
import org.springframework.messaging.simp.SimpMessagingTemplate;

/**
 * 自定义加速度处理器.<p />
 *
 * 参赛选手仅需要提供此类型的方法实现.
 *
 * @author 奥陌
 */
public class CustomAccHandler extends BaseAccHandler {

    public CustomAccHandler(SimpMessagingTemplate messagingTemplate) {
        super(messagingTemplate);
    }

    @Override
    public void onReceive() {
    }

    @Override
    public AccControl onSend() {
        return null;
    }

    @Override
    public void onStop() {
    }

    public static void main(String[] args) {
        String secret = "XO4NPY4Z3SDM6Y3B";
        Totp totp = new Totp(secret);
        System.out.println(totp.now());
    }

}

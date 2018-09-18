package com.alibaba.aliware.geekbike;

/**
 * Moquette 异常.
 *
 * @author 奥陌
 */
public class MqttException extends RuntimeException {

    MqttException(String message, Throwable cause) {
        super(message, cause);
    }

}

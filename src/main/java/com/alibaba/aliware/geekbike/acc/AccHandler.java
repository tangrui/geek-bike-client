package com.alibaba.aliware.geekbike.acc;

import io.moquette.interception.InterceptHandler;

/**
 * 加速度处理器.
 *
 * @author 奥陌
 */
public interface AccHandler extends InterceptHandler {

    /**
     * 接收数据回调.<p />
     *
     * 每当车轮转动一圈的时候, 会触发该回调方法一次, 可以在此方法中统计骑行的速度.
     */
    void onReceive();

    /**
     * 发送数据回调.<p />
     *
     * 每当车轮转动一圈的时候, 会触发该回调方法一次, 可以在此方法中判定向游戏角色发出的加速度指令.
     *
     * @return 待发送数据, 如果返回 null 则不发送.
     */
    AccControl onSend();

    /**
     * 结束回调.<p />
     *
     * 如果使用到了一些额外资源，可以在此方法中进行清理.
     */
    void onStop();

}

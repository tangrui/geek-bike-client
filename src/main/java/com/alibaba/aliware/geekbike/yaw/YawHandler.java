package com.alibaba.aliware.geekbike.yaw;

import io.moquette.interception.InterceptHandler;

/**
 * 偏航(转弯)处理器.
 *
 * @author 奥陌
 */
public interface YawHandler extends InterceptHandler {

    /**
     * 接收数据回调.<p />
     *
     * 头盔上面的陀螺仪会源源不断的将三个轴向上的旋转角度信息传送过来,
     * 可以在此方法中判定偏航(转弯)的角度.<p />
     *
     * 三个轴向的角度定义如下, 以飞机为例, 假设飞机的重心位置为坐标系原点,
     * 延机身的方向为 x 轴, 延机翼的方向为 y 轴, 垂直于机身平面的方向为 z 轴, 则:
     * <ul>
     *     <li>绕 x 轴旋转的角度称为滚转(Roll)角, 描述飞机的翻转程度.</li>
     *     <li>绕 y 轴旋转的角度称为俯仰(Pitch)角, 描述飞机的俯仰程度.</li>
     *     <li>绕 z 轴旋转的角度称为偏航(Yaw)角, 描述飞机偏离当前航向的程度.</li>
     * </ul>
     * 由此可见, 偏航角恰恰是用来控制飞机行进方向的. 有关以上角度更详细的解释, 请参考有关欧拉角的定义.
     *
     * @param x 绕 x 轴的转角.
     * @param y 绕 y 轴的转角.
     * @param z 绕 z 轴的转角.
     */
    void onReceive(double x, double y, double z);

    /**
     * 发送数据回调.<p />
     *
     * 每当有数据输入的时候都会触发该方法向游戏中的角色发送偏航(转弯)指令,
     * 即左转({@link YawControl#LEFT LEFT}),
     * 右转({@link YawControl#RIGHT RIGHT}), 还是保持当前航向不变({@link YawControl#AHEAD AHEAD}).
     *
     * @return 待发送数据.
     */
    YawControl onSend();

    /**
     * 结束回调.<p />
     *
     * 如果使用到了一些额外资源，可以在此方法中进行清理.
     */
    void onStop();

}

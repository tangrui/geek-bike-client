package com.alibaba.aliware.geekbike.acc;

import com.coreoz.wisp.Scheduler;
import com.coreoz.wisp.schedule.Schedules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 自定义加速度处理器.<p />
 *
 * 参赛选手仅需要提供此类型的方法实现.
 *
 * @author 奥陌
 */
public class CustomAccHandler extends BaseAccHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomAccHandler.class);

    private static final int THRESHOLD = 2;
    private static final int INTERVAL = 1500;

    private AtomicInteger counter = new AtomicInteger();
    private Scheduler scheduler = new Scheduler();
    private AccControl control;

    public CustomAccHandler(SimpMessagingTemplate messagingTemplate) {
        super(messagingTemplate);

        this.scheduler.schedule(
            this::computeAcc,
            Schedules.fixedDelaySchedule(Duration.ofMillis(INTERVAL)));
    }

    @Override
    public void onReceive() {
        this.counter.incrementAndGet();
    }

    @Override
    public AccControl onSend() {
        return this.control;
    }

    private void computeAcc() {
        int acc = this.counter.get();
        if (acc == THRESHOLD) {
            this.control = AccControl.UP;
        } else {
            this.control = AccControl.DOWN;
        }
        log.debug("acc={}, control={}", acc, this.control);
        this.counter.set(0);
    }

    @Override
    public void onStop() {
        this.scheduler.gracefullyShutdown();
    }

}

package com.orangecode.tianmu.consumer;

import com.alibaba.fastjson.JSON;
import com.orangecode.tianmu.model.dto.bullet.SendBulletRequest;
import com.orangecode.tianmu.service.BulletService;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/**
 * RocketMQ 消费者
 * 优化：批量消费消息，提高 MySQL 写入性能
 */
@Component
@Slf4j
@RocketMQMessageListener(
        topic = "tianmu-topic",
        consumerGroup = "tianmuorange-consumer-group",
        consumeMode = ConsumeMode.CONCURRENTLY,
        consumeThreadNumber = 20
)
public class RocketMQConsumer implements RocketMQListener<String> {

    @Resource
    private BulletService bulletService;

    // 批量处理缓冲队列
    private final BlockingQueue<SendBulletRequest> bufferQueue = new LinkedBlockingQueue<>(10000);
    // 批量处理大小
    private static final int BATCH_SIZE = 50;
    // 批量处理超时（毫秒）
    private static final int BATCH_TIMEOUT_MS = 100;

    // 初始化批量处理线程
    public RocketMQConsumer() {
        // 启动批量处理线程
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "batch-insert-thread");
            t.setDaemon(true);
            return t;
        });
        executor.scheduleAtFixedRate(this::processBatch, BATCH_TIMEOUT_MS, BATCH_TIMEOUT_MS, TimeUnit.MILLISECONDS);
    }

    @Override
    public void onMessage(String message) {
        SendBulletRequest request = JSON.parseObject(message, SendBulletRequest.class);
        Long bulletId = request.getBulletId();

        // 1. 校验弹幕是否已存在
        if (bulletService.bulletExists(bulletId)) {
            log.debug("弹幕已存在，跳过保存，bulletId: {}", bulletId);
            return;
        }

        // 2. 加入批量处理队列
        boolean offered = bufferQueue.offer(request);
        if (!offered) {
            // 队列满，直接处理（降级方案）
            log.warn("批量队列已满，直接处理，bulletId: {}", bulletId);
            bulletService.saveBulletToMySQL(request);
        }
    }

    /**
     * 批量处理弹幕保存
     */
    private void processBatch() {
        List<SendBulletRequest> batch = new ArrayList<>(BATCH_SIZE);
        bufferQueue.drainTo(batch, BATCH_SIZE);

        if (batch.isEmpty()) {
            return;
        }

        try {
            long start = System.currentTimeMillis();
            bulletService.saveBulletBatch(batch);
            long cost = System.currentTimeMillis() - start;
            log.info("批量保存弹幕成功，数量: {}, 耗时: {}ms", batch.size(), cost);
        } catch (Exception e) {
            log.error("批量保存弹幕失败，数量: {}, 原因: {}", batch.size(), e.getMessage(), e);
            // 降级：逐条处理
            for (SendBulletRequest request : batch) {
                try {
                    bulletService.saveBulletToMySQL(request);
                } catch (Exception ex) {
                    log.error("单条保存失败，bulletId: {}", request.getBulletId(), ex);
                }
            }
        }
    }
}


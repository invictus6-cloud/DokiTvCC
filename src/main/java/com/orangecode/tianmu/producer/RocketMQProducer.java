package com.orangecode.tianmu.producer;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Component;

/**
 * RocketMQ 生产者
 * 优化：支持异步发送，提高吞吐量
 */
@Slf4j
@Component
public class RocketMQProducer {

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 同步发送（保留用于重要消息）
     */
    public void sendMessage(String topic, String message) {
        rocketMQTemplate.convertAndSend(topic, message);
    }

    /**
     * 异步发送（用于高并发场景，提高 QPS）
     */
    public void sendMessageAsync(String topic, String message) {
        rocketMQTemplate.asyncSend(topic, message, new SendCallback() {
            @Override
            public void onSuccess(SendResult sendResult) {
                // 异步发送成功，无需处理
            }

            @Override
            public void onException(Throwable e) {
                // 异步发送失败，记录日志
                log.warn("RocketMQ 异步发送失败: {}", e.getMessage());
            }
        });
    }
}
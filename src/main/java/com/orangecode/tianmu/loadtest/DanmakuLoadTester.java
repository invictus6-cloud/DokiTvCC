package com.orangecode.tianmu.loadtest;

import com.alibaba.fastjson.JSON;
import com.orangecode.tianmu.model.dto.bullet.SendBulletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.*;

/**
 * 弹幕压力测试工具
 */
@Slf4j
@Component
public class DanmakuLoadTester {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${server.port:8101}")
    private int serverPort;

    private final ExecutorService executor = Executors.newFixedThreadPool(200);

    // 真实用户ID列表（从数据库获取）
    private final Long[] realUserIds = {
        2037450528545464320L,
        2037450535084384256L,
        2037451067849072640L,
        2037451371004977152L
    };

    public String scenario1_BurstDanmaku(Long videoId) {
        int userCount = 250;
        int msgPerUser = 40;

        CountDownLatch latch = new CountDownLatch(userCount);
        for (int i = 0; i < userCount; i++) {
            final int userIndex = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < msgPerUser; j++) {
                        SendBulletRequest req = new SendBulletRequest();
                        req.setVideoId(videoId);
                        // 循环使用真实用户ID
                        req.setUserId(realUserIds[userIndex % realUserIds.length]);
                        req.setContent("压力测试弹幕 #" + j + " from user=" + userIndex);
                        req.setPlaybackTime((double) (j % 60));
                        req.setColor("#FFFFFF");
                        req.setBulletId(System.currentTimeMillis() + ThreadLocalRandom.current().nextLong(1000, 9999));

                        String apiUrl = String.format("http://localhost:%d/api/video/send/bullet", serverPort);
                        restTemplate.postForEntity(apiUrl, req, String.class);
                    }
                } catch (Exception e) {
                    log.error("压力测试发送失败 userIndex={}, error={}", userIndex, e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            boolean finished = latch.await(180, TimeUnit.SECONDS);
            return finished ? "场景1完成" : "场景1部分完成，超时";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "场景1被中断";
        }
    }

    public String scenario2_ConnectionSpike(Long videoId) {
        // 由于本项目 WebSocket 客户端未必稳定，这里用 HTTP 逐步模拟大量并发发送
        int connectionCount = 2000;
        CountDownLatch latch = new CountDownLatch(connectionCount);

        for (int i = 0; i < connectionCount; i++) {
            final int userIndex = i;
            executor.submit(() -> {
                try {
                    SendBulletRequest req = new SendBulletRequest();
                    req.setVideoId(videoId);
                    // 循环使用真实用户ID
                    req.setUserId(realUserIds[userIndex % realUserIds.length]);
                    req.setContent("连接突增测试 弹幕 from user " + userIndex);
                    req.setPlaybackTime(0.0);
                    req.setColor("#FF0000");
                    req.setBulletId(System.currentTimeMillis() + ThreadLocalRandom.current().nextLong(1000, 9999));
                    String apiUrl = String.format("http://localhost:%d/api/video/send/bullet", serverPort);
                    restTemplate.postForEntity(apiUrl, req, String.class);
                } catch (Exception e) {
                    log.error("场景2发送失败 userIndex={}, error={}", userIndex, e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }
        try {
            boolean finished = latch.await(180, TimeUnit.SECONDS);
            return finished ? "场景2完成" : "场景2部分完成，超时";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "场景2被中断";
        }
    }

    public String scenario3_HotVideo(Long videoId) {
        // 先调用场景1写入数据，再模拟大量读取
        scenario1_BurstDanmaku(videoId);

        int viewerCount = 1000;
        CountDownLatch latch = new CountDownLatch(viewerCount);

        for (int i = 0; i < viewerCount; i++) {
            executor.submit(() -> {
                try {
                    String apiUrl = String.format("http://localhost:%d/api/video/bullets/range?videoId=%d&startTime=0&endTime=60", serverPort, videoId);
                    restTemplate.getForEntity(apiUrl, String.class);
                } catch (Exception e) {
                    log.error("场景3读取失败, error={}", e.getMessage());
                } finally {
                    latch.countDown();
                }
            });
        }

        try {
            boolean finished = latch.await(180, TimeUnit.SECONDS);
            return finished ? "场景3完成" : "场景3部分完成，超时";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "场景3被中断";
        }
    }
}

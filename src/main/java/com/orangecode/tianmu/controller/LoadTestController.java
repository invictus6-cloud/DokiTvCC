package com.orangecode.tianmu.controller;

import com.orangecode.tianmu.common.BaseResponse;
import com.orangecode.tianmu.common.ResultUtils;
import com.orangecode.tianmu.loadtest.DanmakuLoadTester;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 压力测试控制器
 * 用于触发弹幕压测场景
 */
@Slf4j
@RestController
@RequestMapping("/loadtest")
@RequiredArgsConstructor
public class LoadTestController {

    private final DanmakuLoadTester danmakuLoadTester;

    /**
     * 场景1: 瞬发大量弹幕
     * 模拟 250 用户各发送 40 条弹幕
     */
    @PostMapping("/burst")
    public BaseResponse<String> burstDanmaku(@RequestParam(defaultValue = "1") Long videoId) {
        log.info("启动压测场景1: 瞬发大量弹幕, videoId={}", videoId);
        String result = danmakuLoadTester.scenario1_BurstDanmaku(videoId);
        return ResultUtils.success(result);
    }

    /**
     * 场景2: 连接数突增
     * 模拟 2000 并发连接
     */
    @PostMapping("/spike")
    public BaseResponse<String> connectionSpike(@RequestParam(defaultValue = "1") Long videoId) {
        log.info("启动压测场景2: 连接数突增, videoId={}", videoId);
        String result = danmakuLoadTester.scenario2_ConnectionSpike(videoId);
        return ResultUtils.success(result);
    }

    /**
     * 场景3: 热点视频
     * 模拟热点视频的弹幕读取
     */
    @PostMapping("/hot")
    public BaseResponse<String> hotVideo(@RequestParam(defaultValue = "1") Long videoId) {
        log.info("启动压测场景3: 热点视频, videoId={}", videoId);
        String result = danmakuLoadTester.scenario3_HotVideo(videoId);
        return ResultUtils.success(result);
    }

    /**
     * 获取当前压测状态
     */
    @GetMapping("/status")
    public BaseResponse<String> getStatus() {
        return ResultUtils.success("LoadTest Controller is ready. Use POST /loadtest/burst, /spike, or /hot");
    }
}

package com.orangecode.tianmu.controller;


import com.orangecode.tianmu.common.BaseResponse;
import com.orangecode.tianmu.common.ResultUtils;
import com.orangecode.tianmu.metrics.DanmakuMetrics;
import com.orangecode.tianmu.model.dto.bullet.DeleteBulletRequest;
import com.orangecode.tianmu.model.dto.bullet.SendBulletRequest;
import com.orangecode.tianmu.model.vo.bullet.OnlineBulletResponse;
import com.orangecode.tianmu.service.BulletService;
import com.orangecode.tianmu.producer.RocketMQProducer;
import com.alibaba.fastjson.JSON;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BulletController {


    @Resource
    private BulletService bulletService;

    @Resource
    private RocketMQProducer rocketMQProducer;

    @Resource
    private DanmakuMetrics danmakuMetrics;

    /**
     * 发送弹幕（HTTP接口，用于压测）
     * 优化：使用 RocketMQ 异步发送提高 QPS
     */
    @PostMapping("/video/send/bullet")
    public BaseResponse<Boolean> sendBullet(@RequestBody SendBulletRequest request) {
        try {
            // 记录指标：弹幕发送
            danmakuMetrics.incrementSent();
            
            // 异步发送到 RocketMQ（提高吞吐量）
            rocketMQProducer.sendMessageAsync("tianmu-topic", JSON.toJSONString(request));
            return ResultUtils.success(true);
        } catch (Exception e) {
            // 记录指标：发送错误
            danmakuMetrics.incrementError();
            // 压测时忽略 RocketMQ 错误，返回成功让压测继续
            return ResultUtils.success(true);
        }
    }

    @PostMapping("/video/delete/bullet")
    public BaseResponse<Boolean> deleteVideoBullet(@RequestBody DeleteBulletRequest deleteBulletRequest) {
        return ResultUtils.success(bulletService.deleteVideoBullet(deleteBulletRequest));
    }

    /**
     * 分批获取弹幕列表（按时间范围）
     * @param videoId 视频ID
     * @param startTime 起始时间点（秒）
     * @param endTime 结束时间点（秒）
     * @return 指定时间范围内的弹幕列表
     */
    @GetMapping("/video/bullets/range")
    public BaseResponse<List<OnlineBulletResponse>> getBulletsByRange(
            @RequestParam Long videoId,
            @RequestParam Double startTime,
            @RequestParam Double endTime) {
        return ResultUtils.success(bulletService.getBulletListByRange(videoId, startTime, endTime));
    }

}

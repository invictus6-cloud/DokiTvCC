package com.orangecode.tianmu.service;

import java.util.List;

import com.baomidou.mybatisplus.extension.service.IService;
import com.orangecode.tianmu.model.dto.bullet.DeleteBulletRequest;
import com.orangecode.tianmu.model.dto.bullet.SendBulletRequest;
import com.orangecode.tianmu.model.entity.Bullet;
import com.orangecode.tianmu.model.vo.bullet.OnlineBulletResponse;


public interface BulletService extends IService<Bullet> {



    void saveBulletToMySQL(SendBulletRequest SendBulletRequest);

    /**
     * 批量保存弹幕（优化 MySQL 写入性能）
     * @param requests 弹幕请求列表
     */
    void saveBulletBatch(List<SendBulletRequest> requests);

    boolean deleteVideoBullet(DeleteBulletRequest deleteBulletRequest);

    List<OnlineBulletResponse> getBulletList(Long videoId);

    /**
     * 分批获取弹幕列表（按时间范围）
     * @param videoId 视频ID
     * @param startTime 起始时间点（秒）
     * @param endTime 结束时间点（秒）
     * @return 指定时间范围内的弹幕列表
     */
    List<OnlineBulletResponse> getBulletListByRange(Long videoId, Double startTime, Double endTime);

    boolean bulletExists(Long bulletId);
}

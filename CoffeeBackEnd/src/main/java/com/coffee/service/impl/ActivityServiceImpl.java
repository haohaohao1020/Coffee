package com.coffee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.coffee.entity.Activity;
import com.coffee.mapper.ActivityMapper;
import com.coffee.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ActivityMapper activityMapper;

    @Override
    public Activity getCurrentActivity() {
        LocalDateTime now = LocalDateTime.now();
        Activity activity = activityMapper.selectOne(
            new LambdaQueryWrapper<Activity>()
                .eq(Activity::getStatus, 1)
                .le(Activity::getStartTime, now)
                .ge(Activity::getEndTime, now)
                .orderByDesc(Activity::getCreateTime)
                .last("LIMIT 1")
        );

        if (activity == null) {
            activity = new Activity();
            activity.setId(1L);
            activity.setTitle("开业大酬宾");
            activity.setContent("全场饮品买一送一！\n\n活动时间：5月1日-5月7日\n\n*本活动不与其他优惠同享");
            activity.setImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=coffee%20shop%20grand%20opening%20promotion%20poster%20warm%20colors&image_size=landscape_16_9");
            activity.setStartTime(LocalDateTime.now().minusDays(7));
            activity.setEndTime(LocalDateTime.now().plusDays(30));
            activity.setStatus(1);
        }
        return activity;
    }
}

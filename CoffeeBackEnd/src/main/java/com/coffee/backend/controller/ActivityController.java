package com.coffee.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffee.backend.common.Result;
import com.coffee.backend.entity.Activity;
import com.coffee.backend.mapper.ActivityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping("/current")
    public Result<Map<String, Object>> getCurrent() {
        Activity activity = activityService.getCurrentActivity();
        Map<String, Object> result = new HashMap<>();
        result.put("hasPopup", activity != null);
        if (activity != null) {
            result.put("id", activity.getId());
            result.put("title", activity.getTitle());
            result.put("content", activity.getContent());
            result.put("image", activity.getImage());
        }
        return Result.success(result);
    }
}

@Service
class ActivityService extends ServiceImpl<ActivityMapper, Activity> {

    public Activity getCurrentActivity() {
        LocalDateTime now = LocalDateTime.now();
        return this.getOne(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getStatus, 1)
                        .le(Activity::getStartTime, now)
                        .ge(Activity::getEndTime, now)
                        .orderByDesc(Activity::getCreateTime)
        );
    }
}

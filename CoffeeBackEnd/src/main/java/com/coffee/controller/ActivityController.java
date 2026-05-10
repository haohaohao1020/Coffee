package com.coffee.controller;

import com.coffee.common.Result;
import com.coffee.entity.Activity;
import com.coffee.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/activity")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping("/current")
    public Result<Activity> getCurrentActivity() {
        Activity activity = activityService.getCurrentActivity();
        return Result.success(activity);
    }
}

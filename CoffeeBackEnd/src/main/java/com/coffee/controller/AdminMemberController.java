package com.coffee.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coffee.common.EmployeeContext;
import com.coffee.common.Result;
import com.coffee.entity.Employee;
import com.coffee.entity.Order;
import com.coffee.entity.RechargeRecord;
import com.coffee.entity.User;
import com.coffee.mapper.EmployeeMapper;
import com.coffee.mapper.OrderMapper;
import com.coffee.mapper.RechargeRecordMapper;
import com.coffee.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/member")
@RequiredArgsConstructor
public class AdminMemberController {

    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final RechargeRecordMapper rechargeRecordMapper;
    private final EmployeeMapper employeeMapper;

    @GetMapping("/list")
    public Result<Page<User>> getMemberList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer level,
            @RequestParam(required = false) String keyword) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (level != null) {
            wrapper.eq(User::getMemberLevel, level);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                .like(User::getPhone, keyword)
                .or()
                .like(User::getNickname, keyword)
            );
        }
        wrapper.orderByDesc(User::getJoinDate);
        
        Page<User> result = userMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getMemberDetail(@PathVariable Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("会员不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        
        List<Order> orders = orderMapper.selectList(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, id)
                .orderByDesc(Order::getCreateTime)
        );
        result.put("orders", orders);
        
        List<RechargeRecord> rechargeRecords = rechargeRecordMapper.selectList(
            new LambdaQueryWrapper<RechargeRecord>()
                .eq(RechargeRecord::getUserId, id)
                .orderByDesc(RechargeRecord::getCreateTime)
        );
        result.put("rechargeRecords", rechargeRecords);
        
        return Result.success(result);
    }

    @PostMapping("/update")
    public Result<Void> updateMember(@RequestBody User user) {
        User exist = userMapper.selectById(user.getId());
        if (exist == null) {
            return Result.error("会员不存在");
        }
        
        if (user.getNickname() != null) exist.setNickname(user.getNickname());
        if (user.getAvatar() != null) exist.setAvatar(user.getAvatar());
        if (user.getMemberLevel() != null) {
            exist.setMemberLevel(user.getMemberLevel());
            if (user.getMemberLevel() == 1) {
                exist.setMemberLevelName("普通会员");
            } else if (user.getMemberLevel() == 2) {
                exist.setMemberLevelName("银卡会员");
            } else if (user.getMemberLevel() == 3) {
                exist.setMemberLevelName("金卡会员");
            }
        }
        if (user.getMemberLevelName() != null) exist.setMemberLevelName(user.getMemberLevelName());
        exist.setUpdateTime(LocalDateTime.now());
        
        userMapper.updateById(exist);
        return Result.success();
    }

    @PostMapping("/add")
    public Result<Void> addMember(@RequestBody User user) {
        if (user.getPhone() == null || user.getPhone().isEmpty()) {
            return Result.error("手机号不能为空");
        }
        
        Long existCount = userMapper.selectCount(
            new LambdaQueryWrapper<User>().eq(User::getPhone, user.getPhone())
        );
        if (existCount > 0) {
            return Result.error("该手机号已注册");
        }
        
        user.setJoinDate(LocalDateTime.now());
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        if (user.getMemberLevel() == null) {
            user.setMemberLevel(1);
            user.setMemberLevelName("普通会员");
        } else if (user.getMemberLevel() == 2) {
            user.setMemberLevelName("银卡会员");
        } else if (user.getMemberLevel() == 3) {
            user.setMemberLevelName("金卡会员");
        }
        if (user.getPoints() == null) {
            user.setPoints(0);
        }
        if (user.getBalance() == null) {
            user.setBalance(BigDecimal.ZERO);
        }
        if (user.getTotalSpent() == null) {
            user.setTotalSpent(BigDecimal.ZERO);
        }
        user.setDeleted(0);
        
        userMapper.insert(user);
        return Result.success();
    }

    @PostMapping("/recharge")
    public Result<Void> recharge(@RequestParam Long userId, 
                                  @RequestParam BigDecimal amount,
                                  @RequestParam(required = false) BigDecimal bonusAmount,
                                  @RequestParam(required = false) String remark) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("会员不存在");
        }
        
        if (bonusAmount == null) {
            bonusAmount = BigDecimal.ZERO;
        }
        
        BigDecimal currentBalance = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        user.setBalance(currentBalance.add(amount).add(bonusAmount));
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        Long operatorId = EmployeeContext.getCurrentId();
        String operatorName = "系统";
        if (operatorId != null) {
            Employee emp = employeeMapper.selectById(operatorId);
            if (emp != null) {
                operatorName = emp.getRealName();
            }
        }
        
        RechargeRecord record = new RechargeRecord();
        record.setUserId(userId);
        record.setAmount(amount);
        record.setBonusAmount(bonusAmount);
        record.setOperatorId(operatorId);
        record.setOperatorName(operatorName);
        record.setRemark(remark);
        record.setCreateTime(LocalDateTime.now());
        rechargeRecordMapper.insert(record);
        
        return Result.success();
    }

    @PostMapping("/adjustPoints")
    public Result<Void> adjustPoints(@RequestParam Long userId,
                                      @RequestParam Integer points,
                                      @RequestParam(required = false) String remark) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("会员不存在");
        }
        
        int currentPoints = user.getPoints() != null ? user.getPoints() : 0;
        int newPoints = Math.max(0, currentPoints + points);
        user.setPoints(newPoints);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
        
        Long operatorId = EmployeeContext.getCurrentId();
        String operatorName = "系统";
        if (operatorId != null) {
            Employee emp = employeeMapper.selectById(operatorId);
            if (emp != null) {
                operatorName = emp.getRealName();
            }
        }
        
        RechargeRecord record = new RechargeRecord();
        record.setUserId(userId);
        record.setBonusPoints(points);
        record.setOperatorId(operatorId);
        record.setOperatorName(operatorName);
        record.setRemark(remark);
        record.setCreateTime(LocalDateTime.now());
        rechargeRecordMapper.insert(record);
        
        return Result.success();
    }

    @GetMapping("/orders/{userId}")
    public Result<List<Order>> getMemberOrders(@PathVariable Long userId,
                                                @RequestParam(defaultValue = "1") Integer page,
                                                @RequestParam(defaultValue = "20") Integer size) {
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
            .eq(Order::getUserId, userId)
            .orderByDesc(Order::getCreateTime);
        
        Page<Order> result = orderMapper.selectPage(pageParam, wrapper);
        return Result.success(result.getRecords());
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Long totalCount = userMapper.selectCount(null);
        Long vipCount = userMapper.selectCount(
            new LambdaQueryWrapper<User>().gt(User::getMemberLevel, 1)
        );
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", totalCount);
        result.put("vipCount", vipCount);
        result.put("normalCount", totalCount - vipCount);
        
        return Result.success(result);
    }

    @GetMapping("/levels")
    public Result<List<Map<String, Object>>> getLevels() {
        List<Map<String, Object>> levels = java.util.Arrays.asList(
            createLevel(1, "普通会员", 0, "首次注册"),
            createLevel(2, "银卡会员", 500, "累计消费满500元"),
            createLevel(3, "金卡会员", 2000, "累计消费满2000元")
        );
        return Result.success(levels);
    }

    private Map<String, Object> createLevel(Integer level, String name, Integer threshold, String condition) {
        Map<String, Object> map = new HashMap<>();
        map.put("level", level);
        map.put("name", name);
        map.put("threshold", threshold);
        map.put("condition", condition);
        map.put("discount", level == 3 ? 0.85 : (level == 2 ? 0.9 : 1.0));
        return map;
    }
}

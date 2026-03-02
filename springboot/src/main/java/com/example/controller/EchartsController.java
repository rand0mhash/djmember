package com.example.controller;

import com.example.common.Result;
import com.example.entity.Activity;
import com.example.entity.Member;
import com.example.service.ActivityService;
import com.example.service.AdminService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/echarts")
public class EchartsController {
    @Resource
    private ActivityService activityService;

    @Resource
    private AdminService memberService;

    @RequestMapping("/statusCount")
    public Result statusCount() {
        List<String> targetStatus = List.of("入党申请人", "入党积极分子", "发展对象", "预备党员");
        ZoneId zone = ZoneId.of("Asia/Shanghai");
        LocalDate currentDate = LocalDate.now(zone);

        // 1. 查询所有成员
        List<Member> memberList = Optional.ofNullable(memberService.selectAll(new Member()))
                .orElse(Collections.emptyList());

        // 2. 计算满一年（>=1年）
        LocalDate oneYearAgo = currentDate.minusYears(1);

        // 3. 按状态分组，并收集成员姓名列表
        Map<String, List<String>> statusMemberMap = memberList.stream()
                .filter(member -> {
                    LocalDate joinDate = member.getJoinDate();
                    String idStatus = member.getIdStatus();
                    return joinDate != null
                            && idStatus != null
                            && (joinDate.isBefore(oneYearAgo) || joinDate.isEqual(oneYearAgo))
                            && targetStatus.contains(idStatus)
                            && member.getName() != null; // 过滤姓名为空的成员
                })
                .collect(Collectors.groupingBy(
                        Member::getIdStatus,
                        Collectors.mapping(Member::getName, Collectors.toList())
                ));

        // 4. 构造结果（确保每个状态都有 people 字段）
        List<Map<String, Object>> result = targetStatus.stream()
                .map(status -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    List<String> members = statusMemberMap.getOrDefault(status, new ArrayList<>()); // 使用 ArrayList 确保字段存在
                    map.put("name", status);
                    map.put("value", members.size());
                    map.put("people", members); // 关键：添加 people 字段
                    return map;
                })
                .collect(Collectors.toList());

        return Result.success(result);
    }
    @RequestMapping("/pie")
    public Result pie() {
        // 1. 查询所有活动
        List<Activity> activityList = activityService.selectAll(new Activity());

        // 2. 按类型分组并统计数量（使用 Stream API）
        Map<String, Long> typeCountMap = activityList.stream()
                .collect(Collectors.groupingBy(
                        Activity::getType,
                        Collectors.counting()
                ));

        // 3. 构造唯一类型的结果列表
        List<Map<String, Object>> result = typeCountMap.entrySet().stream()
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("name", entry.getKey());
                    map.put("value", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());

        return Result.success(result);
    }


}
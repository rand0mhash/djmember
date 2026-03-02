package com.example.controller;


import com.example.common.Result;
import com.example.entity.Sconfirm;
import com.example.service.NoticeService;
import com.example.service.SconfirmService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/sconfirm")
public class SconfirmController {

    @Resource
    private SconfirmService sconfirmService;

    @Resource
    private NoticeService noticeService;

    // 确认公告接口
    @PostMapping("/add")
    public Result addSconfirm(@RequestBody Sconfirm form) { // 使用 @RequestBody 接收 JSON 数据
        if (form.getUserId() == null || form.getStudyId() == null) {
            return Result.error("参数不能为空");
        }

        try {
            sconfirmService.sconfirmStudy(form.getUserId(), form.getStudyId());
            return Result.success();
        } catch (DuplicateKeyException e) {
            return Result.error("请勿重复确认");
        }
    }


    // 获取确认状态接口
    @GetMapping("/status")
    public Result getSconfirmStatus(@RequestParam Integer noticeId,
                                     @RequestParam Integer userId) {
        Integer sconfirmedCount = sconfirmService.countByStudyId(noticeId);
        Integer totalMembers = noticeService.countTotalMembers();
        boolean isSconfirmed = sconfirmService.checkSconfirmed(userId, noticeId);
        return Result.success(Map.of(
                "sconfirmedCount", sconfirmedCount,
                "totalMembers", totalMembers,
                "isSconfirmed", isSconfirmed
        ));
    }
}

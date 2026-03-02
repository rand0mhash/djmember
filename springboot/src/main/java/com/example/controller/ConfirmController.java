package com.example.controller;


import com.example.common.Result;
import com.example.entity.Confirm;
import com.example.service.ConfirmService;
import com.example.service.NoticeService;
import jakarta.validation.Valid;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/confirm")
public class ConfirmController {

    @Resource
    private ConfirmService confirmService;

    @Resource
    private NoticeService noticeService;

    // 确认公告接口
    @PostMapping("/add")
    public Result addConfirm(@RequestBody Confirm form) { // 使用 @RequestBody 接收 JSON 数据
        if (form.getUserId() == null || form.getNoticeId() == null) {
            return Result.error("参数不能为空");
        }

        try {
            confirmService.confirmNotice(form.getUserId(), form.getNoticeId());
            return Result.success();
        } catch (DuplicateKeyException e) {
            return Result.error("请勿重复确认");
        }
    }


    // 获取确认状态接口
    @GetMapping("/status")
    public Result getConfirmStatus(@RequestParam Integer noticeId,
                                   @RequestParam Integer userId) {
        Integer confirmedCount = confirmService.countByNoticeId(noticeId);
        Integer totalMembers = noticeService.countTotalMembers();
        boolean isConfirmed = confirmService.checkConfirmed(userId, noticeId);
        return Result.success(Map.of(
                "confirmedCount", confirmedCount,
                "totalMembers", totalMembers,
                "isConfirmed", isConfirmed
        ));
    }
}

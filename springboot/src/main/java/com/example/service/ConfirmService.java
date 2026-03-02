package com.example.service;

import com.example.mapper.ConfirmMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConfirmService {

    @Resource
    private ConfirmMapper confirmMapper;

    @Transactional
    // 确认公告
    public void confirmNotice(Integer userId, Integer noticeId) {
        confirmMapper.insertConfirm(userId, noticeId);
    }

    // 统计某公告的确认人数
    public Integer countByNoticeId(Integer noticeId) {
        return confirmMapper.countByNoticeId(noticeId);
    }

    // 检查用户是否已确认某公告
    public boolean checkConfirmed(Integer userId, Integer noticeId) {
        Integer count = confirmMapper.checkConfirmed(userId, noticeId);
        return count != null && count > 0;
    }
}
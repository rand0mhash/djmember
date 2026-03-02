package com.example.service;

import com.example.mapper.SconfirmMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SconfirmService {

    @Resource
    private SconfirmMapper sconfirmMapper;

    @Transactional
    // 确认公告
    public void sconfirmStudy(Integer userId, Integer studyId) {
        sconfirmMapper.insertSconfirm(userId, studyId);
    }

    // 统计某公告的确认人数
    public Integer countByStudyId(Integer studyId) {
        return sconfirmMapper.countByStudyId(studyId);
    }

    // 检查用户是否已确认某公告
    public boolean checkSconfirmed(Integer userId, Integer studyId) {
        Integer count = sconfirmMapper.checkSconfirmed(userId, studyId);
        return count != null && count > 0;
    }
}
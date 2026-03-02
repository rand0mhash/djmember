package com.example.service;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.example.entity.Notice;
import com.example.mapper.ConfirmMapper;
import com.example.mapper.NoticeMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class NoticeService {

    @Resource//将一个对象注入到另一个对象中
    NoticeMapper noticeMapper;
    @Resource//将一个对象注入到另一个对象中
    ConfirmMapper confirmMapper;

    public List<Notice> selectAll(Notice notice) {
        return noticeMapper.selectAll(notice);
    }

    public PageInfo<Notice> selectPage(Integer pageNum, Integer pageSize, Notice notice) {
        //开启分页查询
        PageHelper.startPage(pageNum, pageSize);
        List<Notice> list = noticeMapper.selectAll(notice);
        return PageInfo.of(list);
    }

    public void update(Notice notice) {
        noticeMapper.updateById(notice);
    }

    public void deleteById(Integer id) {
        noticeMapper.deleteById(id);
    }

    public void deleteBatch(List<Notice> list) {
        for (Notice notice : list) {
            this.deleteById(notice.getId());
        }
    }

    public void add(Notice notice) {
        notice.setTime(DateUtil.now());
        noticeMapper.insert(notice);
    }

    public List<Notice> count(Notice notice) {
        return noticeMapper.count(notice);
    }

    public Integer countConfirmedUsers(Integer noticeId) {
        return confirmMapper.countByNoticeId(noticeId);
    }

    // 统计总成员数
    public Integer countTotalMembers() {
        return noticeMapper.countAllMembers();
    }

    // 获取已确认成员列表
    public List<Map<String, Object>> getConfirmedMembers(Integer noticeId) {
        return confirmMapper.getConfirmedMembers(noticeId);
    }

    // 获取未确认成员列表
    public List<Map<String, Object>> getUnconfirmedMembers(Integer noticeId) {
        return confirmMapper.getUnconfirmedMembers(noticeId);
    }


    public List<Map<String, Object>> getAllMembersWithStatus(Integer id) {
        return List.of();
    }
}









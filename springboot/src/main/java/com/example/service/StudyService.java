package com.example.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.example.entity.Member;
import com.example.entity.Notice;
import com.example.entity.Study;
import com.example.mapper.MemberMapper;
import com.example.mapper.StudyMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudyService {
    @Resource//将一个对象注入到另一个对象中
    StudyMapper studyMapper;

    public List<Study> selectAll(Study study) {
        return studyMapper.selectAll(study);
    }
    public PageInfo<Study> selectPage(Integer pageNum, Integer pageSize, Study study) {
        //开启分页查询
        PageHelper.startPage(pageNum,pageSize);
        List<Study> list = studyMapper.selectAll(study);
        return PageInfo.of(list);
    }
    public void update(Study study) {
        studyMapper.updateById(study);
    }

    public void deleteById(Integer id) {
        studyMapper.deleteById(id);
    }

    public void deleteBatch(List<Study> list) {
        for (Study study : list) {
            this.deleteById(study.getId());
        }
    }

    public void add(Study study) {
        study.setUploadTime(DateUtil.now());
        studyMapper.insert(study);
    }




}

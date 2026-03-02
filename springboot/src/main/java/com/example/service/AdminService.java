package com.example.service;

import cn.hutool.core.util.StrUtil;
import com.example.entity.Member;
import com.example.exception.CustomerExeption;
import com.example.mapper.MemberMapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Resource//将一个对象注入到另一个对象中
    MemberMapper memberMapper;

    public List<Member> selectAll(Member member) {
       return memberMapper.selectAll(member);
    }



    public PageInfo<Member> selectPage(Integer pageNum, Integer pageSize, Member member) {
        // 确保member对象不为null
        if (member == null) {
            member = new Member();
        }

        // 处理idStatus参数
        if (member.getIdStatus() != null && member.getIdStatus().contains(",")) {
            String[] statusArray = member.getIdStatus().split(",");
            member.setIdStatusArray(statusArray);
        }

        // 开启分页查询
        PageHelper.startPage(pageNum, pageSize);

        // 执行查询
        List<Member> list = memberMapper.selectAll(member);
        return PageInfo.of(list);
    }





    public void update(Member member) {
        memberMapper.updateById(member);
    }
    public void deleteById(Integer id) {
        memberMapper.deleteById(id);
    }
    public void deleteBatch(List<Member> list) {
        for (Member member : list) {
            this.deleteById(member.getId());
        }
    }

    public void add(Member member) {
        if (StrUtil.isBlank(member.getPassword())){
            member.setPassword("123456");
        }
        memberMapper.insert(member);
    }


    public Member login(Member member) {
        //验证账号是否存在
        Member dbmember = memberMapper.selectByIdCard(member.getIdCard());
        if (dbmember==null){
            throw new CustomerExeption("账号不存在");
        }
//        验证密码是否存在
        if (!dbmember.getPassword().equals(member.getPassword())){
            throw new CustomerExeption("密码错误");
        }
        return dbmember;
    }


    public void UpdatePassword(Member member) {
        Member dbmember = memberMapper.selectByIdCard(member.getIdCard());
        if (dbmember == null) {
            throw new CustomerExeption("原密码错误");
        }
        memberMapper.updateByIdCard(member);
    }

    public List<Member> findByStatusIn(List<String> statusList) {
        return memberMapper.selectByStatusIn(statusList);
    }
}



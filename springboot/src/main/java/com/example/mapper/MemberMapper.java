package com.example.mapper;

import com.example.entity.Member;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.List;
//定义mapper方法
public interface MemberMapper {

    List<Member> selectAll(Member member);

    void insert(Member member);
    @Select("select * FROM member where name=#{name} ")

    Member selectByName(String name);

    void updateById(Member member);

    @Delete("delete FROM `member` where id = #{id}")

    void deleteById(Integer id);

    Member selectByIdCard(String idCard);


    void updateByIdCard(Member member);

    List<Member> selectByExample(Member member);

    List<Member> selectByStatusIn(@Param("statusList") List<String> statusList);
}

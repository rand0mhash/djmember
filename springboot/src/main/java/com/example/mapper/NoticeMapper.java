package com.example.mapper;

import com.example.entity.Notice;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

//定义mapper方法
public interface NoticeMapper {

    List<Notice> selectAll(Notice notice);

    void insert(Notice notice);
    @Select("select * FROM notice where title=#{title} ")

    Notice selectByTitle(String title);

    void updateById(Notice notice);

    @Delete("delete FROM `notice` where id = #{id}")
    void deleteById(Integer id);


    List<Notice> count(Notice notice);

    Integer countAllMembers();
}

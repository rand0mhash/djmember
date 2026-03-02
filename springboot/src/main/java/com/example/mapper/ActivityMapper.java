package com.example.mapper;

import com.example.entity.Activity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

//定义mapper方法
public interface ActivityMapper {

    List<Activity> selectAll(Activity activity);

    void insert(Activity activity);
    @Select("select * FROM activity where title=#{title} ")

    Activity selectByTitle(String title);

    void updateById(Activity activity);

    @Delete("delete FROM `activity` where id = #{id}")
    void deleteById(Integer id);



}

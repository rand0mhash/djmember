package com.example.mapper;

import com.example.entity.Member;
import com.example.entity.Notice;
import com.example.entity.Study;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface StudyMapper {
    List<Study> selectAll(Study study);

    void updateById(Study study);

    @Delete("delete FROM `study` where id = #{id}")
    void deleteById(Integer id);

    void insert(Study study);

}
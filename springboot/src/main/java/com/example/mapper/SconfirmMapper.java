package com.example.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SconfirmMapper {

    // 统计某公告的确认人数
    Integer countByStudyId(@Param("studyId") Integer study_id);

    // 获取已确认成员列表
    List<Map<String, Object>> getSconfirmedMembers(@Param("studyId") Integer study_id);

    // 获取未确认成员列表
    List<Map<String, Object>> getUnsconfirmedMembers(@Param("studyId") Integer study_id);

    // 插入确认记录
    void insertSconfirm(
            @Param("userId") Integer user_id,
            @Param("studyId") Integer study_id
    );

    // 检查用户是否已确认某公告（需添加@Param注解）
    Integer checkSconfirmed(
            @Param("userId") Integer user_id,
            @Param("studyId") Integer study_id
    );



}

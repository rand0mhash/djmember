package com.example.mapper;

import com.example.entity.Question;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface QuestionMapper {
    @Select("SELECT * FROM question")
    List<Question> getAllQuestions();

    @Select("SELECT correct_answer FROM question WHERE id = #{questionId}")
    String getCorrectAnswerById(Long questionId);
}
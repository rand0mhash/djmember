package com.example.service;


import com.example.entity.Question;
import com.example.mapper.QuestionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService {
    @Autowired
    private QuestionMapper questionMapper;

    public List<Question> getAllQuestions() {
        return questionMapper.getAllQuestions();
    }

    public boolean checkAnswer(Long questionId, String userAnswer) {
        String correctAnswer = questionMapper.getCorrectAnswerById(questionId);
        return correctAnswer != null && correctAnswer.equals(userAnswer);
    }
}
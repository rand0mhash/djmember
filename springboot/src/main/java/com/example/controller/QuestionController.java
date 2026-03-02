package com.example.controller;

import com.example.entity.Question;
import com.example.service.QuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    @Autowired
    private QuestionService questionService;

    @GetMapping
    public List<Question> getAllQuestions() {
        return questionService.getAllQuestions();
    }

    @PostMapping("/{questionId}/check")
    public boolean checkAnswer(@PathVariable Long questionId, @RequestBody String userAnswer) {
        return questionService.checkAnswer(questionId, userAnswer);
    }
}
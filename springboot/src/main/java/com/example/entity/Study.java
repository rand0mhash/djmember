package com.example.entity;
import java.time.LocalDate;

public class Study {
    private Integer id;
    private String title;
    private String type;
    private String url;
    private String uploadTime;
    private String uploaderId;
    private String ids;
    private String questionText;
    private String correctAnswer;
    private String correctAnswerA;
    private String correctAnswerB;
    private String correctAnswerC;
    private String correctAnswerD;

    public String getCorrectAnswerA() {
        return correctAnswerA;
    }

    public void setCorrectAnswerA(String correctAnswerA) {
        this.correctAnswerA = correctAnswerA;
    }

    public String getCorrectAnswerB() {
        return correctAnswerB;
    }

    public void setCorrectAnswerB(String correctAnswerB) {
        this.correctAnswerB = correctAnswerB;
    }

    public String getCorrectAnswerC() {
        return correctAnswerC;
    }

    public void setCorrectAnswerC(String correctAnswerC) {
        this.correctAnswerC = correctAnswerC;
    }

    public String getCorrectAnswerD() {
        return correctAnswerD;
    }

    public void setCorrectAnswerD(String correctAnswerD) {
        this.correctAnswerD = correctAnswerD;
    }



    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }


    public String getUploaderId() {
        return uploaderId;
    }

    public void setUploaderId(String uploaderId) {
        this.uploaderId = uploaderId;
    }

    public String getIds() {
        return ids;
    }

    public void setIds(String ids) {
        this.ids = ids;
    }

    public String getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(String uploadTime) {
        this.uploadTime = uploadTime;
    }
}

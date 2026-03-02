package com.example.entity;
//系统公告
public class Notice {
    private Integer id;
    private String title;
    private String content;
    private String time;
    private String person;
    private String number;
    private String numberperson;
    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getNumberperson() {
        return numberperson;
    }

    public void setNumberperson(String numberperson) {
        this.numberperson = numberperson;
    }




    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPerson() {
        return person;
    }

    public void setPerson(String person) {
        this.person = person;
    }


}

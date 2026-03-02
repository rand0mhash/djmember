package com.example.entity;

import java.time.LocalDate;

public class Confirm {
    private Integer id;

    public Integer getUser_id() {
        return user_id;
    }

    public void setUser_id(Integer user_id) {
        this.user_id = user_id;
    }

    public Integer getNotice_id() {
        return notice_id;
    }

    public void setNotice_id(Integer notice_id) {
        this.notice_id = notice_id;
    }

    public LocalDate getConfirm_time() {
        return confirm_time;
    }

    public void setConfirm_time(LocalDate confirm_time) {
        this.confirm_time = confirm_time;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
    private Integer userId;
    private Integer noticeId;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getNoticeId() {
        return noticeId;
    }

    public void setNoticeId(Integer noticeId) {
        this.noticeId = noticeId;
    }

    private Integer user_id;
    private Integer notice_id;
    private LocalDate confirm_time;
}

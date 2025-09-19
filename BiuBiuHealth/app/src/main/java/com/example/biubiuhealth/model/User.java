package com.example.biubiuhealth.model;

import androidx.annotation.NonNull;

public class User {
    private String username;
    private String password;
    private Integer height;

    public User() {
        // 空构造函数，不设置任何默认值
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.height = 160;
    }

    public User(String username, String password, Integer height) {
        this.username = username;
        this.password = password;
        this.height = height;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    @NonNull
    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", height=" + height +
                '}';
    }
}

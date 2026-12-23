package com.example.melodystream2.models;

public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private boolean isNewUser;

    public UserResponse() {
    }

    public UserResponse(Long id, String name, String email, boolean isNewUser) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.isNewUser = isNewUser;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isNewUser() {
        return isNewUser;
    }

    public void setNewUser(boolean newUser) {
        isNewUser = newUser;
    }
}

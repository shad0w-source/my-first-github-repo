package com.lms.model;

import java.time.LocalDate;

public class Member {
    private int id;
    private String memberId;
    private String name;
    private String role;
    private String email;
    private LocalDate joinedDate;
    private String status; // Active, Inactive

    public Member() {}

    public Member(String memberId, String name, String role, String email, LocalDate joinedDate, String status) {
        this.memberId = memberId;
        this.name = name;
        this.role = role;
        this.email = email;
        this.joinedDate = joinedDate;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getJoinedDate() { return joinedDate; }
    public void setJoinedDate(LocalDate joinedDate) { this.joinedDate = joinedDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

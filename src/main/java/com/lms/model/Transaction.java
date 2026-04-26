package com.lms.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Transaction {
    private int id;
    private int memberId;
    private int bookId;
    private String action; // Borrow, Return
    private LocalDateTime dateTime;
    private LocalDate dueDate;
    private String status; // Active, Returned, Overdue

    // Denormalized fields for display
    private String memberName;
    private String bookTitle;

    public Transaction() {}

    public Transaction(int memberId, int bookId, String action, LocalDateTime dateTime, LocalDate dueDate, String status) {
        this.memberId = memberId;
        this.bookId = bookId;
        this.action = action;
        this.dateTime = dateTime;
        this.dueDate = dueDate;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getMemberId() { return memberId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }
    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
}

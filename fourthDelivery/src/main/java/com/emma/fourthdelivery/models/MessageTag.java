package com.emma.fourthdelivery.models;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

public class MessageTag implements Serializable {

    @NotNull(message = "Id is required")
    @Min(value = 0, message = "Value must be positive")
    private Integer messageTagId = 0;

    @NotNull(message = "Message id is required")
    @Min(value = 1, message = "Message id must be positive")
    private Integer messageId;

    @NotNull(message = "Tag id is required")
    @Min(value = 1, message = "Tag id must be positive")
    private Integer tagId;

    @NotNull(message = "Assignment type is required")
    private AssignmentType assignmentType;

    @NotNull(message = "Assignment date is required")
    @PastOrPresent(message = "Assignment date cannot be a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate assignmentDate;

    @NotNull(message = "Status is required")
    private AssignmentStatus status;

    private String messageSubject;

    private String tagName;

    public MessageTag() {
    }

    public MessageTag(Integer messageId, Integer tagId, AssignmentType assignmentType, LocalDate assignmentDate, AssignmentStatus status) {
        this.messageId = messageId;
        this.tagId = tagId;
        this.assignmentType = assignmentType;
        this.assignmentDate = assignmentDate;
        this.status = status;
    }

    public Integer getMessageTagId() {
        return messageTagId;
    }

    public void setMessageTagId(Integer messageTagId) {
        this.messageTagId = messageTagId;
    }

    public Integer getMessageId() {
        return messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    public Integer getTagId() {
        return tagId;
    }

    public void setTagId(Integer tagId) {
        this.tagId = tagId;
    }

    public AssignmentType getAssignmentType() {
        return assignmentType;
    }

    public void setAssignmentType(AssignmentType assignmentType) {
        this.assignmentType = assignmentType;
    }

    public LocalDate getAssignmentDate() {
        return assignmentDate;
    }

    public void setAssignmentDate(LocalDate assignmentDate) {
        this.assignmentDate = assignmentDate;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }

    public String getMessageSubject() {
        return messageSubject;
    }

    public void setMessageSubject(String messageSubject) {
        this.messageSubject = messageSubject;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    @Override
    public String toString() {
        return "[" +
                "messageTagId= " + messageTagId +
                ", messageId= " + messageId +
                ", tagId= " + tagId +
                ", assignmentType= " + assignmentType +
                ", assignmentDate= " + assignmentDate +
                ", status= " + status + "]";
    }
}
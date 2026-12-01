package com.emma.fourthdelivery.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

public class Message implements Serializable {

    @NotNull(message = "Id is required")
    @Min(value = 0, message = "Value must be positive")
    private Integer messageId = 0;

    @NotNull(message = "Message type is required")
    private MessageType messageType;

    @NotNull(message = "Sent date is required")
    @PastOrPresent(message = "Sent date cannot be a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate sentDate;

    @NotBlank(message = "Subject is required")
    @Size(min = 5, max = 200, message = "Subject must be 5-200 characters")
    private String subject;

    @NotBlank(message = "Content is required")
    @Size(min = 1, max = 10000, message = "Content is required")
    private String content;

    @NotNull(message = "Status is required")
    private MessageStatus status;

    public Message() {
    }

    public Message(MessageType messageType, LocalDate sentDate, String subject, String content, MessageStatus status) {
        this.messageType = messageType;
        this.sentDate = sentDate;
        this.subject = subject;
        this.content = content;
        this.status = status;
    }

    public Integer getMessageId() {
        return messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    public MessageType getMessageType() {
        return messageType;
    }

    public void setMessageType(MessageType messageType) {
        this.messageType = messageType;
    }

    public LocalDate getSentDate() {
        return sentDate;
    }

    public void setSentDate(LocalDate sentDate) {
        this.sentDate = sentDate;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public void setStatus(MessageStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "[" +
                "messageId= " + messageId +
                ", messageType= " + messageType +
                ", sentDate= " + sentDate +
                ", subject= " + subject +
                ", content= " + content +
                ", status= " + status + "]";
    }
}
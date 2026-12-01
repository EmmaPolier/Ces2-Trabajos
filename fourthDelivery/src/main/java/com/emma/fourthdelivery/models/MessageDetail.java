package com.emma.fourthdelivery.models;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

public class MessageDetail implements Serializable {

    @NotNull(message = "Id is required")
    @Min(value = 0, message = "Value must be positive")
    private Integer messageDetailId = 0;

    @NotNull(message = "Message id is required")
    @Min(value = 1, message = "Message id must be positive")
    private Integer messageId;

    @NotNull(message = "Priority type is required")
    private PriorityType priorityType;

    @PastOrPresent(message = "Read date cannot be a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate readDate;

    @NotBlank(message = "Content hash is required")
    @Size(min = 32, max = 255, message = "Content hash must be 32-255 characters")
    private String contentHash;

    private Boolean isEncrypted = false;

    public MessageDetail() {
    }

    public MessageDetail(Integer messageId, PriorityType priorityType, LocalDate readDate, String contentHash, Boolean isEncrypted) {
        this.messageId = messageId;
        this.priorityType = priorityType;
        this.readDate = readDate;
        this.contentHash = contentHash;
        this.isEncrypted = isEncrypted;
    }

    public Integer getMessageDetailId() {
        return messageDetailId;
    }

    public void setMessageDetailId(Integer messageDetailId) {
        this.messageDetailId = messageDetailId;
    }

    public Integer getMessageId() {
        return messageId;
    }

    public void setMessageId(Integer messageId) {
        this.messageId = messageId;
    }

    public PriorityType getPriorityType() {
        return priorityType;
    }

    public void setPriorityType(PriorityType priorityType) {
        this.priorityType = priorityType;
    }

    public LocalDate getReadDate() {
        return readDate;
    }

    public void setReadDate(LocalDate readDate) {
        this.readDate = readDate;
    }

    public String getContentHash() {
        return contentHash;
    }

    public void setContentHash(String contentHash) {
        this.contentHash = contentHash;
    }

    public Boolean getIsEncrypted() {
        return isEncrypted;
    }

    public void setIsEncrypted(Boolean isEncrypted) {
        this.isEncrypted = isEncrypted;
    }

    @Override
    public String toString() {
        return "[" +
                "messageDetailId= " + messageDetailId +
                ", messageId= " + messageId +
                ", priorityType= " + priorityType +
                ", readDate= " + readDate +
                ", contentHash= " + contentHash +
                ", isEncrypted= " + isEncrypted + "]";
    }
}
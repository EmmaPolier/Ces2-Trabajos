package com.emma.fithdelivery.models;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "mensaje_etiqueta", uniqueConstraints = @UniqueConstraint(
        name = "uq_mensaje_etiqueta", columnNames = {"id_mensaje", "id_etiqueta"}))
public class MessageTag implements Serializable {

    @NotNull(message = "Id is required")
    @Min(value = 0, message = "Value must be positive")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mensaje_etiqueta")
    private Integer messageTagId = 0;

    @Column(name = "id_mensaje", nullable = false)
    @NotNull(message = "Message id is required")
    @Min(value = 1, message = "Message id must be positive")
    private Integer messageId;

    @Column(name = "id_etiqueta", nullable = false)
    @NotNull(message = "Tag id is required")
    @Min(value = 1, message = "Tag id must be positive")
    private Integer tagId;

    @ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @JoinColumn(name = "id_mensaje", insertable = false, updatable = false)
    private Message message;

    @ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @JoinColumn(name = "id_etiqueta", insertable = false, updatable = false)
    private Tag tag;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_asignacion", nullable = false)
    @NotNull(message = "Assignment type is required")
    private AssignmentType assignmentType;

    @Column(name = "fecha_asignacion", nullable = false)
    @NotNull(message = "Assignment date is required")
    @PastOrPresent(message = "Assignment date cannot be a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate assignmentDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    @NotNull(message = "Status is required")
    private AssignmentStatus status;

    @Transient
    private String messageSubject;

    @Transient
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

    public Message getMessage() {
        return message;
    }

    public void setMessage(Message message) {
        this.message = message;
    }

    public Tag getTag() {
        return tag;
    }

    public void setTag(Tag tag) {
        this.tag = tag;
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
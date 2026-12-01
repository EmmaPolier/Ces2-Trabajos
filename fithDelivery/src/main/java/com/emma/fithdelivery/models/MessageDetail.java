package com.emma.fithdelivery.models;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "detalle", uniqueConstraints = @UniqueConstraint(name = "uq_detalle_mensaje", columnNames = "id_mensaje"))
public class MessageDetail implements Serializable {

    @NotNull(message = "Id is required")
    @Min(value = 0, message = "Value must be positive")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detalle_mensaje")
    private Integer messageDetailId = 0;

    @Column(name = "id_mensaje", nullable = false)
    @NotNull(message = "Message id is required")
    @Min(value = 1, message = "Message id must be positive")
    private Integer messageId;

    @OneToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @JoinColumn(name = "id_mensaje", insertable = false, updatable = false)
    private Message message;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_prioridad", nullable = false)
    @NotNull(message = "Priority type is required")
    private PriorityType priorityType;

    @Column(name = "fecha_lectura")
    @PastOrPresent(message = "Read date cannot be a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate readDate;

    @Column(name = "hash_contenido", nullable = false, length = 255)
    @NotBlank(message = "Content hash is required")
    @Size(min = 32, max = 255, message = "Content hash must be 32-255 characters")
    private String contentHash;

    @Column(name = "es_cifrado", nullable = false)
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

    public Message getMessage() {
        return message;
    }

    public void setMessage(Message message) {
        this.message = message;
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
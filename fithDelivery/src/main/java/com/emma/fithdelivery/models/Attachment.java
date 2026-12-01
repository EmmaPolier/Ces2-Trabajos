package com.emma.fithdelivery.models;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "mensajeadjunto")
public class Attachment implements Serializable {

    @NotNull(message = "Id is required")
    @Min(value = 0, message = "Value must be positive")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_adjunto")
    private Integer attachmentId = 0;

    @Column(name = "id_mensaje", nullable = false)
    @NotNull(message = "Message id is required")
    @Min(value = 1, message = "Message id must be positive")
    private Integer messageId;

    @ManyToOne(fetch = jakarta.persistence.FetchType.LAZY)
    @JoinColumn(name = "id_mensaje", insertable = false, updatable = false)
    private Message message;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_adjunto", nullable = false)
    @NotNull(message = "Attachment type is required")
    private AttachmentType attachmentType;

    @Column(name = "fecha_adjuncion", nullable = false)
    @NotNull(message = "Attachment date is required")
    @PastOrPresent(message = "Attachment date cannot be a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate attachmentDate;

    @Column(name = "nombre_archivo", nullable = false, length = 200)
    @NotBlank(message = "File name is required")
    @Size(min = 1, max = 200, message = "File name must be 1-200 characters")
    private String fileName;

    @Column(name = "tamano_kb", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Size in KB is required")
    @DecimalMin(value = "0.01", inclusive = true, message = "Size must be greater than 0")
    @Digits(integer = 8, fraction = 2, message = "Size must have up to 8 integer digits and 2 decimals")
    private BigDecimal sizeKb;

    public Attachment() {
    }

    public Attachment(Integer messageId, AttachmentType attachmentType, LocalDate attachmentDate, String fileName, BigDecimal sizeKb) {
        this.messageId = messageId;
        this.attachmentType = attachmentType;
        this.attachmentDate = attachmentDate;
        this.fileName = fileName;
        this.sizeKb = sizeKb;
    }

    public Integer getAttachmentId() {
        return attachmentId;
    }

    public void setAttachmentId(Integer attachmentId) {
        this.attachmentId = attachmentId;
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

    public AttachmentType getAttachmentType() {
        return attachmentType;
    }

    public void setAttachmentType(AttachmentType attachmentType) {
        this.attachmentType = attachmentType;
    }

    public LocalDate getAttachmentDate() {
        return attachmentDate;
    }

    public void setAttachmentDate(LocalDate attachmentDate) {
        this.attachmentDate = attachmentDate;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public BigDecimal getSizeKb() {
        return sizeKb;
    }

    public void setSizeKb(BigDecimal sizeKb) {
        this.sizeKb = sizeKb;
    }

    @Override
    public String toString() {
        return "[" +
                "attachmentId= " + attachmentId +
                ", messageId= " + messageId +
                ", attachmentType= " + attachmentType +
                ", attachmentDate= " + attachmentDate +
                ", fileName= " + fileName +
                ", sizeKb= " + sizeKb + "]";
    }
}
package com.emma.fithdelivery.models;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "etiqueta")
public class Tag implements Serializable {

    @OneToMany(mappedBy = "tag")
    private List<MessageTag> messageAssignments = new ArrayList<>();

    @NotNull(message = "Id is required")
    @Min(value = 0, message = "Value must be positive")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_etiqueta")
    private Integer tagId = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_etiqueta", nullable = false)
    @NotNull(message = "Tag type is required")
    private TagType tagType;

    @Column(name = "fecha_creacion", nullable = false)
    @NotNull(message = "Creation date is required")
    @PastOrPresent(message = "Creation date cannot be a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate creationDate;

    @Column(name = "nombre_etiqueta", nullable = false, length = 100)
    @NotBlank(message = "Tag name is required")
    @Size(min = 2, max = 100, message = "Tag name must be 2-100 characters")
    private String tagName;

    @Column(name = "color", nullable = false, length = 20)
    @NotBlank(message = "Color is required")
    @Size(min = 3, max = 20, message = "Color must be 3-20 characters")
    private String color;

    public Tag() {
    }

    public Tag(TagType tagType, LocalDate creationDate, String tagName, String color) {
        this.tagType = tagType;
        this.creationDate = creationDate;
        this.tagName = tagName;
        this.color = color;
    }

    public Integer getTagId() {
        return tagId;
    }

    public void setTagId(Integer tagId) {
        this.tagId = tagId;
    }

    public TagType getTagType() {
        return tagType;
    }

    public void setTagType(TagType tagType) {
        this.tagType = tagType;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDate creationDate) {
        this.creationDate = creationDate;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    @Override
    public String toString() {
        return "[" +
                "tagId= " + tagId +
                ", tagType= " + tagType +
                ", creationDate= " + creationDate +
                ", tagName= " + tagName +
                ", color= " + color + "]";
    }
}
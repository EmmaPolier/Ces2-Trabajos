package com.emma.fourthdelivery.models;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;

public class Tag implements Serializable {

    @NotNull(message = "Id is required")
    @Min(value = 0, message = "Value must be positive")
    private Integer tagId = 0;

    @NotNull(message = "Tag type is required")
    private TagType tagType;

    @NotNull(message = "Creation date is required")
    @PastOrPresent(message = "Creation date cannot be a future date")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate creationDate;

    @NotBlank(message = "Tag name is required")
    @Size(min = 2, max = 100, message = "Tag name must be 2-100 characters")
    private String tagName;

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
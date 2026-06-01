package com.example.tour_service.Dto;

import com.example.tour_service.Enum.Difficulty;

import java.util.Set;

public class CreateTourDto {
    private String title;
    private String description;
    private Difficulty difficulty;
    private Set<String> tags;  // tagNames, ne Tag objekte
    private Double price;

    public CreateTourDto() {
    }

    public CreateTourDto(String title, String description, Difficulty difficulty, Set<String> tags) {
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.tags = tags;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getPrice() {
        return price;
    }
}

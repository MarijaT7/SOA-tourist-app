package com.example.tour_service.Dto;

import com.example.tour_service.Enum.Difficulty;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class TourPreviewDto {

    private Long id;
    private String title;
    private String description;
    private Difficulty difficulty;
    private Set<String> tags;
    private Double lengthInKm;
    private LocalDateTime publishedAt;
    private List<TourDurationDto> durations;
    // samo prva tacka
    private KeyPointDto firstKeyPoint;

    public TourPreviewDto() {
    }

    public TourPreviewDto(Long id, String title, String description, Difficulty difficulty, Set<String> tags, Double lengthInKm, LocalDateTime publishedAt, List<TourDurationDto> durations, KeyPointDto firstKeyPoint) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.tags = tags;
        this.lengthInKm = lengthInKm;
        this.publishedAt = publishedAt;
        this.durations = durations;
        this.firstKeyPoint = firstKeyPoint;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Double getLengthInKm() {
        return lengthInKm;
    }

    public void setLengthInKm(Double lengthInKm) {
        this.lengthInKm = lengthInKm;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public List<TourDurationDto> getDurations() {
        return durations;
    }

    public void setDurations(List<TourDurationDto> durations) {
        this.durations = durations;
    }

    public KeyPointDto getFirstKeyPoint() {
        return firstKeyPoint;
    }

    public void setFirstKeyPoint(KeyPointDto firstKeyPoint) {
        this.firstKeyPoint = firstKeyPoint;
    }
}
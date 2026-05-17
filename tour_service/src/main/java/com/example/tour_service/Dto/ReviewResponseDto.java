package com.example.tour_service.Dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class ReviewResponseDto {

    private Long id;
    private Long tourId;
    private Integer score;
    private String comment;
    private LocalDate tourDate;
    private LocalDateTime postedAt;
    private List<String> pictures;
    private TouristProfileDto tourist;

    public ReviewResponseDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTourId() { return tourId; }
    public void setTourId(Long tourId) { this.tourId = tourId; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDate getTourDate() { return tourDate; }
    public void setTourDate(LocalDate tourDate) { this.tourDate = tourDate; }
    public LocalDateTime getPostedAt() { return postedAt; }
    public void setPostedAt(LocalDateTime postedAt) { this.postedAt = postedAt; }
    public List<String> getPictures() { return pictures; }
    public void setPictures(List<String> pictures) { this.pictures = pictures; }
    public TouristProfileDto getTourist() { return tourist; }
    public void setTourist(TouristProfileDto tourist) { this.tourist = tourist; }
}
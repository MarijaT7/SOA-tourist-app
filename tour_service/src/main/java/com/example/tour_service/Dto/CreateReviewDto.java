package com.example.tour_service.Dto;

import java.time.LocalDate;
import java.util.List;

public class CreateReviewDto {

    private Integer score;
    private String comment;
    private LocalDate tourDate;
    private List<String> pictures;

    public CreateReviewDto() {}

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDate getTourDate() { return tourDate; }
    public void setTourDate(LocalDate tourDate) { this.tourDate = tourDate; }
    public List<String> getPictures() { return pictures; }
    public void setPictures(List<String> pictures) { this.pictures = pictures; }
}
package com.example.tour_service.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class CompletedKeyPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long keyPointId;

    @Column(nullable = false)
    private LocalDateTime completionDateTime;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tour_execution_id", nullable = false)
    private TourExecution tourExecution;

    public CompletedKeyPoint() {
    }

    public CompletedKeyPoint(Long id, Long keyPointId, LocalDateTime completionDateTime, TourExecution tourExecution) {
        this.id = id;
        this.keyPointId = keyPointId;
        this.completionDateTime = completionDateTime;
        this.tourExecution = tourExecution;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getKeyPointId() {
        return keyPointId;
    }

    public void setKeyPointId(Long keyPointId) {
        this.keyPointId = keyPointId;
    }

    public LocalDateTime getCompletionDateTime() {
        return completionDateTime;
    }

    public void setCompletionDateTime(LocalDateTime completionDateTime) {
        this.completionDateTime = completionDateTime;
    }

    public TourExecution getTourExecution() {
        return tourExecution;
    }

    public void setTourExecution(TourExecution tourExecution) {
        this.tourExecution = tourExecution;
    }
}

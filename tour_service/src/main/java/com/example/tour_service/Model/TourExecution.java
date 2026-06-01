package com.example.tour_service.Model;

import com.example.tour_service.Enum.TourExecutionStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class TourExecution {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long touristId;

    @Column(nullable = false)
    private Long tourId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TourExecutionStatus status = TourExecutionStatus.ACTIVE;

    @Column(nullable = false)
    private LocalDateTime startDateTime;

    @Column
    private LocalDateTime completionDateTime;

    @Column
    private LocalDateTime abandonmentDateTime;

    @Column
    private LocalDateTime lastActivityDateTime;

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "position_id")
    private Position position;

    @OneToMany(mappedBy = "tourExecution", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CompletedKeyPoint> completedKeyPoints = new ArrayList<>();

    public TourExecution() {
    }

    public TourExecution(Long id, Long touristId, Long tourId, TourExecutionStatus status, LocalDateTime startDateTime, LocalDateTime completionDateTime, LocalDateTime abandonmentDateTime, LocalDateTime lastActivityDateTime, Position position, List<CompletedKeyPoint> completedKeyPoints) {
        this.id = id;
        this.touristId = touristId;
        this.tourId = tourId;
        this.status = status;
        this.startDateTime = startDateTime;
        this.completionDateTime = completionDateTime;
        this.abandonmentDateTime = abandonmentDateTime;
        this.lastActivityDateTime = lastActivityDateTime;
        this.position = position;
        this.completedKeyPoints = completedKeyPoints;
    }

    public void addCompletedKeyPoint(CompletedKeyPoint completedKeyPoint) {
        completedKeyPoints.add(completedKeyPoint);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTouristId() {
        return touristId;
    }

    public void setTouristId(Long touristId) {
        this.touristId = touristId;
    }

    public Long getTourId() {
        return tourId;
    }

    public void setTourId(Long tourId) {
        this.tourId = tourId;
    }

    public TourExecutionStatus getStatus() {
        return status;
    }

    public void setStatus(TourExecutionStatus status) {
        this.status = status;
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public void setStartDateTime(LocalDateTime startDateTime) {
        this.startDateTime = startDateTime;
    }

    public LocalDateTime getCompletionDateTime() {
        return completionDateTime;
    }

    public void setCompletionDateTime(LocalDateTime completionDateTime) {
        this.completionDateTime = completionDateTime;
    }

    public LocalDateTime getAbandonmentDateTime() {
        return abandonmentDateTime;
    }

    public void setAbandonmentDateTime(LocalDateTime abandonmentDateTime) {
        this.abandonmentDateTime = abandonmentDateTime;
    }

    public LocalDateTime getLastActivityDateTime() {
        return lastActivityDateTime;
    }

    public void setLastActivityDateTime(LocalDateTime lastActivityDateTime) {
        this.lastActivityDateTime = lastActivityDateTime;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public List<CompletedKeyPoint> getCompletedKeyPoints() {
        return completedKeyPoints;
    }

    public void setCompletedKeyPoints(List<CompletedKeyPoint> completedKeyPoints) {
        this.completedKeyPoints = completedKeyPoints;
    }
}

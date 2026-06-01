package com.example.tour_service.Dto;

import com.example.tour_service.Enum.Difficulty;
import com.example.tour_service.Enum.Status;
import com.example.tour_service.Model.Tag;
import com.example.tour_service.Model.Tour;

import java.time.LocalDateTime;
import java.util.Set;

public class TourWithGuideDto {

    // ===== Podaci o turi =====
    private Long id;
    private Long authorId;
    private String title;
    private String description;
    private Difficulty difficulty;
    private Set<Tag> tags;
    private Status status;
    private Double price;
    private LocalDateTime createdAt;
    private LocalDateTime publishedAt;
    private LocalDateTime archivedAt;
    private Double lengthInKm;

    // ===== Podaci o vodiču (iz stakeholder-service) =====
    private String guideFirstName;
    private String guideLastName;
    private String guideUsername;
    private String guideEmail;

    public TourWithGuideDto() {}

    // ===== Static factory metoda =====
    public static TourWithGuideDto from(Tour tour,
                                        String firstName,
                                        String lastName,
                                        String username,
                                        String email) {
        TourWithGuideDto dto = new TourWithGuideDto();

        dto.setId(tour.getId());
        dto.setAuthorId(tour.getAuthorId());
        dto.setTitle(tour.getTitle());
        dto.setDescription(tour.getDescription());
        dto.setDifficulty(tour.getDifficulty());
        dto.setTags(tour.getTags());
        dto.setStatus(tour.getStatus());
        dto.setPrice(tour.getPrice());
        dto.setCreatedAt(tour.getCreatedAt());
        dto.setPublishedAt(tour.getPublishedAt());
        dto.setArchivedAt(tour.getArchivedAt());
        dto.setLengthInKm(tour.getLengthInKm());

        dto.setGuideFirstName(firstName);
        dto.setGuideLastName(lastName);
        dto.setGuideUsername(username);
        dto.setGuideEmail(email);

        return dto;
    }

    // ===== Getteri i Setteri =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getAuthorId() { return authorId; }
    public void setAuthorId(Long authorId) { this.authorId = authorId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }

    public Set<Tag> getTags() { return tags; }
    public void setTags(Set<Tag> tags) { this.tags = tags; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getPublishedAt() { return publishedAt; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }

    public LocalDateTime getArchivedAt() { return archivedAt; }
    public void setArchivedAt(LocalDateTime archivedAt) { this.archivedAt = archivedAt; }

    public Double getLengthInKm() { return lengthInKm; }
    public void setLengthInKm(Double lengthInKm) { this.lengthInKm = lengthInKm; }

    public String getGuideFirstName() { return guideFirstName; }
    public void setGuideFirstName(String guideFirstName) { this.guideFirstName = guideFirstName; }

    public String getGuideLastName() { return guideLastName; }
    public void setGuideLastName(String guideLastName) { this.guideLastName = guideLastName; }

    public String getGuideUsername() { return guideUsername; }
    public void setGuideUsername(String guideUsername) { this.guideUsername = guideUsername; }

    public String getGuideEmail() { return guideEmail; }
    public void setGuideEmail(String guideEmail) { this.guideEmail = guideEmail; }
}
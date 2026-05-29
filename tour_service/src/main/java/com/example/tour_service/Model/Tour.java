package com.example.tour_service.Model;

import com.example.tour_service.Enum.Difficulty;
import com.example.tour_service.Enum.Status;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
public class Tour {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column
    private Long authorId;

    @Column
    private String title;

    @Column
    private String description;

    @Enumerated(EnumType.STRING)
    private Difficulty difficulty;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name="tour_tags",
            joinColumns = @JoinColumn(name = "tour_id"),
            inverseJoinColumns = @JoinColumn(name= "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    @Enumerated(EnumType.STRING)
    private Status status;

    @Column
    private Double price;

    @Column
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime publishedAt;

    @Column
    private LocalDateTime archivedAt;

    @Column
    private Double lengthInKm;
    public Tour() {}
/*
    public Tour(Long authorId, String title, String description, Difficulty difficulty, Set<Tag> tags, Status status, Double price, LocalDateTime createdAt){
        this.authorId = authorId;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.tags = tags;
        this.status = status;
        this.price = price;
        this.createdAt = createdAt;
    }
*/
    public Tour(Long id, Long authorId, String title, String description, Difficulty difficulty, Set<Tag> tags, Status status, Double price, LocalDateTime createdAt, LocalDateTime publishedAt, LocalDateTime archivedAt, Double lengthInKm) {
        Id = id;
        this.authorId = authorId;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.tags = tags;
        this.status = status;
        this.price = price;
        this.createdAt = createdAt;
        this.publishedAt = publishedAt;
        this.archivedAt = archivedAt;
        this.lengthInKm = lengthInKm;
    }

    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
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

    public Set<Tag> getTags() {
        return tags;
    }

    public void setTags(Set<Tag> tags) {
        this.tags = tags;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }

    public LocalDateTime getArchivedAt() {
        return archivedAt;
    }

    public void setArchivedAt(LocalDateTime archivedAt) {
        this.archivedAt = archivedAt;
    }

    public Double getLengthInKm() {
        return lengthInKm;
    }

    public void setLengthInKm(Double lengthInKm) {
        this.lengthInKm = lengthInKm;
    }
}

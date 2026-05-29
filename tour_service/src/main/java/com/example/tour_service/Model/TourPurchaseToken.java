package com.example.tour_service.Model;

import jakarta.persistence.*;
import java.time.LocalDateTime;


// Zamisljeno da bude dokaz o kupovini - Koristim kako bih imala vezu izmedju placanja i autorizacije
// Odnosno ako je korisnik stvarno kupio to nešto, znamo da mu možemo prikazati dodatne informacije
// Prednost ovakvog pristupa je bezbednost !!!


@Entity
@Table(name = "tour_purchase_tokens")
public class TourPurchaseToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long touristId;

    @Column(nullable = false)
    private Long tourId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String token;

    @Column(nullable = false)
    private String tourName;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false, updatable = false)
    private LocalDateTime purchasedAt;

    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean used = false;

    @Column
    private LocalDateTime usedAt;

    public TourPurchaseToken() {
    }

    public TourPurchaseToken(Long touristId, Long tourId, String tourName, Double price, String token) {
        this.touristId = touristId;
        this.tourId = tourId;
        this.tourName = tourName;
        this.price = price;
        this.token = token;
        this.purchasedAt = LocalDateTime.now();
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

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTourName() {
        return tourName;
    }

    public void setTourName(String tourName) {
        this.tourName = tourName;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public LocalDateTime getPurchasedAt() {
        return purchasedAt;
    }

    public void setPurchasedAt(LocalDateTime purchasedAt) {
        this.purchasedAt = purchasedAt;
    }

    public Boolean getUsed() {
        return used;
    }

    public void setUsed(Boolean used) {
        this.used = used;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }
}
package com.example.tour_service.Model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shopping_carts")
public class ShoppingCart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long touristId;

    @OneToMany(mappedBy = "shoppingCart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Column(nullable = false, columnDefinition = "DOUBLE DEFAULT 0")
    private Double totalPrice = 0.0;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    public ShoppingCart() {
    }

    // Sva ostala polja se dodaju nakon kreiranja korpe
    public ShoppingCart(Long touristId) {
        this.touristId = touristId;
    }

    // Malo poslovnih metoda - za razmisliti da li prebaciit u servis
    public void addItem(OrderItem item) {
        items.add(item);
        item.setShoppingCart(this);
        recalculateTotal();
    }

    public void removeItem(Long itemId) {
        items.removeIf(item -> item.getId().equals(itemId));
        recalculateTotal();
    }

    public void clearCart() {
        items.clear();
        totalPrice = 0.0;
    }

    public void recalculateTotal() {
        this.totalPrice = items.stream()
                .mapToDouble(OrderItem::getPrice)
                .sum();
        this.updatedAt = LocalDateTime.now();
    }

    public int getItemCount() {
        return items.size();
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

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

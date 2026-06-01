package com.example.tour_service.Repository;
import com.example.tour_service.Model.TourPurchaseToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TourPurchaseTokenRepository extends JpaRepository<TourPurchaseToken, Long> {
    List<TourPurchaseToken> findByTouristId(Long touristId);

    Optional<TourPurchaseToken> findByToken(String token);

    Optional<TourPurchaseToken> findByTouristIdAndTourId(Long touristId, Long tourId);

    boolean existsByTouristIdAndTourId(Long touristId, Long tourId);
}

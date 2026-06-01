package com.example.tour_service.Controller;

import com.example.tour_service.Dto.CreateTourDto;
import com.example.tour_service.Dto.TourPreviewDto;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Service.TourService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tours")
public class TourController {
    private final TourService tourService;
    private final JwtUtil jwtUtil;

    public TourController(TourService tourService, JwtUtil jwtUtil ){
        this.tourService = tourService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createTour(@RequestHeader("Authorization") String authHeader, @RequestBody CreateTourDto createTourDto){
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"guide".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo vodiči mogu da kreiraju ture.");
        }
        Optional<Tour> tour = tourService.createTour(userId, role, createTourDto);
        return tour
                .map(t -> ResponseEntity.ok((Object) t))
                .orElse(ResponseEntity.status(500).body("Tura nije kreirana. Provjeri da li stakeholders servis radi."));

    }

    @GetMapping("/getMyTours")
    public ResponseEntity<?> getMyTours(@RequestHeader("Authorization") String authHeader){
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"guide".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo vodiči mogu da pregledaju svoje ture.");
        }
        List<Tour> tours = tourService.getMyTours(userId);
        return ResponseEntity.ok(tours);
    }

    @PutMapping("/{tourId}/publish")
    public ResponseEntity<?> publishTour(@RequestHeader("Authorization") String authHeader,
                                         @PathVariable Long tourId) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"guide".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo vodiči mogu da objavljuju ture.");
        }
        Tour published = tourService.publishTour(userId, tourId);
        return ResponseEntity.ok(published);
    }
    @PutMapping("/{tourId}/archive")
    public ResponseEntity<?> archiveTour(@RequestHeader("Authorization") String authHeader,
                                         @PathVariable Long tourId) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"guide".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo vodiči mogu da arhiviraju ture.");
        }
        Tour archived = tourService.archiveTour(userId, tourId);
        return ResponseEntity.ok(archived);
    }
    @PutMapping("/{tourId}/reactivate")
    public ResponseEntity<?> reactivateTour(@RequestHeader("Authorization") String authHeader,
                                            @PathVariable Long tourId) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"guide".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo vodiči mogu da reaktiviraju ture.");
        }
        Tour reactivated = tourService.reactivateTour(userId, tourId);
        return ResponseEntity.ok(reactivated);
    }
    @GetMapping("/published")
    public ResponseEntity<?> getPublishedTours(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Ovaj endpoint je namenjen turistima.");
        }
        List<TourPreviewDto> tours = tourService.getPublishedToursForTourist();
        return ResponseEntity.ok(tours);
    }

    @GetMapping("/purchasedTours")
    public ResponseEntity<?> getPurchasedTours(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti mogu da vide svoje kupljene ture!");
        }
        List<Tour> tours = tourService.getPurchasedTours(userId);
        return ResponseEntity.ok(tours);
    }
}

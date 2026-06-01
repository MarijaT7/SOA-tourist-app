package com.example.tour_service.Controller;

import com.example.tour_service.Dto.CreateTourDto;
import com.example.tour_service.Dto.TourPreviewDto;
import com.example.tour_service.Dto.TourWithGuideDto;
import com.example.tour_service.Grpc.StakeholdersGrpcClient;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Service.TourService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import com.example.stakeholders_service.grpc.UserProfileResponse;
import org.springframework.web.bind.annotation.*;
import com.example.tour_service.Grpc.StakeholdersGrpcClient;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/tours")
public class TourController {
    private final TourService tourService;
    private final JwtUtil jwtUtil;
    private final StakeholdersGrpcClient stakeholdersGrpcClient;

    public TourController(TourService tourService, JwtUtil jwtUtil, StakeholdersGrpcClient stakeholdersGrpcClient){
        this.tourService = tourService;
        this.jwtUtil = jwtUtil;
        this.stakeholdersGrpcClient = stakeholdersGrpcClient;
    }

    // STARI
    /*@PostMapping("/create")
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

    }*/
    @PostMapping("/create")
    public ResponseEntity<?> createTour(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody CreateTourDto createTourDto) {

        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);

        if (!"guide".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo vodiči mogu da kreiraju ture.");
        }

        Optional<Tour> tour = tourService.createTour(userId, role, createTourDto);

        if (tour.isEmpty()) {
            return ResponseEntity.status(500)
                    .body("Tura nije kreirana. Proveri da li stakeholders servis radi.");
        }

        // Dohvati podatke o vodiču iz stakeholder-service
        UserProfileResponse guideProfile = stakeholdersGrpcClient.getUserProfile(userId);

        if (guideProfile == null) {
            // Stakeholder servis nije dostupan — vrati turu bez podataka o vodiču
            return ResponseEntity.ok(tour.get());
        }

        // Mapiraj u kombinovani DTO
        TourWithGuideDto response = TourWithGuideDto.from(
                tour.get(),
                guideProfile.getFirstName(),
                guideProfile.getLastName(),
                guideProfile.getUsername(),
                guideProfile.getEmail()
        );

        return ResponseEntity.ok(response);
    }

    // STARI
    /*@GetMapping("/getMyTours")
    public ResponseEntity<?> getMyTours(@RequestHeader("Authorization") String authHeader){
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"guide".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo vodiči mogu da pregledaju svoje ture.");
        }
        List<Tour> tours = tourService.getMyTours(userId);
        return ResponseEntity.ok(tours);
    }*/
    @GetMapping("/getMyTours")
    public ResponseEntity<?> getMyTours(
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);

        if (!"guide".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo vodiči mogu da pregledaju svoje ture.");
        }

        List<Tour> tours = tourService.getMyTours(userId);

        // Jedan poziv — jedan vodič za sve ture (userId je isti za sve)
        UserProfileResponse guideProfile = stakeholdersGrpcClient.getUserProfile(userId);

        if (guideProfile == null) {
            return ResponseEntity.ok(tours); // fallback
        }

        // Mapiraj svaku turu u TourWithGuideDto
        List<TourWithGuideDto> response = tours.stream()
                .map(tour -> TourWithGuideDto.from(
                        tour,
                        guideProfile.getFirstName(),
                        guideProfile.getLastName(),
                        guideProfile.getUsername(),
                        guideProfile.getEmail()
                ))
                .collect(java.util.stream.Collectors.toList());

        return ResponseEntity.ok(response);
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

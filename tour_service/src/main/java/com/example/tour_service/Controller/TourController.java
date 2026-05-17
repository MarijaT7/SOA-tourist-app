package com.example.tour_service.Controller;

import com.example.tour_service.Dto.CreateTourDto;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Service.TourService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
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
        return ResponseEntity.ok(tour);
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
}

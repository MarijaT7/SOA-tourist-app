package com.example.tour_service.Controller;

import com.example.tour_service.Dto.CreateTourDto;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Service.TourService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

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
        String token = authHeader.replace("Bearer ", " ");
        Long userId = jwtUtil.extractUserId(token);
        Optional<Tour> tour = tourService.createTour(userId, createTourDto);
        return ResponseEntity.ok(tour);
    }
}

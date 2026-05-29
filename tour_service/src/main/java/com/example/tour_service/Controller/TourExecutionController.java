package com.example.tour_service.Controller;

import com.example.tour_service.Dto.CurrentPositionDto;
import com.example.tour_service.Dto.TourExecutionEndedDto;
import com.example.tour_service.Model.TourExecution;
import com.example.tour_service.Service.TourExecutionService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/tour-executions")
public class TourExecutionController {
    private final TourExecutionService tourExecutionService;
    private final JwtUtil jwtUtil;

    public TourExecutionController(TourExecutionService tourExecutionService, JwtUtil jwtUtil) {
        this.tourExecutionService = tourExecutionService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/start/{tourId}")
    public ResponseEntity<?> startTourExecution(@RequestHeader("Authorization") String authHeader, @PathVariable Long tourId, @RequestBody CurrentPositionDto currentPositionDto) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti imaju pravo da pokrecu ture!");
        }
        TourExecution tourExecution = tourExecutionService.startTourExecution(userId, tourId, currentPositionDto);
        return ResponseEntity.ok(tourExecution);
    }

    @PatchMapping("/complete/{tourExecutionId}")
    public ResponseEntity<?> completeTourExecution(@RequestHeader("Authorization") String authHeader, @PathVariable Long tourExecutionId) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti imaju pravo da zavrse izvrsavanje ture!");
        }
        TourExecutionEndedDto tourExecution = tourExecutionService.completeTourExecution(userId, tourExecutionId, true);
        return ResponseEntity.ok(tourExecution);
    }

    @PatchMapping("/abandon/{tourExecutionId}")
    public ResponseEntity<?> abandonTourExecution(@RequestHeader("Authorization") String authHeader, @PathVariable Long tourExecutionId) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti imaju pravo da odustanu od izvrsavanja ture!");
        }
        TourExecutionEndedDto tourExecution = tourExecutionService.completeTourExecution(userId, tourExecutionId, false);
        return ResponseEntity.ok(tourExecution);
    }

    @PatchMapping("/nearKeyPoint/{tourExecutionId}")
    public ResponseEntity<?> checkIfNearKeyPoint(@RequestHeader("Authorization") String authHeader, @PathVariable Long tourExecutionId, @RequestBody CurrentPositionDto currentPositionDto) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti imaju pravo da prate svoje kljucne tacke ture!");
        }
        TourExecution tourExecution = tourExecutionService.checkIfNearKeyPoint(userId, tourExecutionId, currentPositionDto);
        return ResponseEntity.ok(tourExecution);
    }
}

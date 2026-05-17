package com.example.tour_service.Controller;

import com.example.tour_service.Dto.CreateTourExecutionDto;
import com.example.tour_service.Dto.CurrentPositionDto;
import com.example.tour_service.Dto.KeyPointDto;
import com.example.tour_service.Dto.TourExecutionDto;
import com.example.tour_service.Exception.NonTouristExecutesTourException;
import com.example.tour_service.Model.TourExecution;
import com.example.tour_service.Service.TourExecutionService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tour-executions")
public class TourExecutionController {
    private final TourExecutionService tourExecutionService;
    private final JwtUtil jwtUtil;

    public TourExecutionController(TourExecutionService tourExecutionService, JwtUtil jwtUtil) {
        this.tourExecutionService = tourExecutionService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/{tourExecutionId}")
    public ResponseEntity<TourExecutionDto> getTourExecution(@RequestHeader("Authorization") String authHeader, @PathVariable Long tourExecutionId) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);

        TourExecutionDto tourExecutionDto = tourExecutionService.getTourExecution(userId, tourExecutionId);
        return ResponseEntity.ok(tourExecutionDto);
    }

    @PostMapping
    public ResponseEntity<TourExecutionDto> createTourExecution(@RequestHeader("Authorization") String authHeader, @RequestBody CreateTourExecutionDto dto) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            throw new NonTouristExecutesTourException();
        }

        TourExecution tourExecution = tourExecutionService.createTourExecution(userId, dto);
        return ResponseEntity.ok(new TourExecutionDto(
                tourExecution.getId(),
                tourExecution.getTourId(),
                tourExecution.getTouristId(),
                tourExecution.getCurrentLongitude(),
                tourExecution.getCurrentLatitude()
        ));
    }

    @PutMapping("/{tourExecutionId}/update-position")
    public ResponseEntity<TourExecutionDto> updatePositionOnTourExecution(@RequestHeader("Authorization") String authHeader, @PathVariable Long tourExecutionId, @RequestBody CurrentPositionDto dto) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            throw new NonTouristExecutesTourException();
        }

        TourExecutionDto tourExecutionDto = tourExecutionService.updatePositionOnTourExecution(userId, tourExecutionId, dto);
        return ResponseEntity.ok(tourExecutionDto);
    }
}

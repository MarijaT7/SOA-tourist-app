package com.example.tour_service.Controller;

import com.example.tour_service.Dto.CreatePositionDto;
import com.example.tour_service.Dto.CurrentPositionDto;
import com.example.tour_service.Dto.PositionDto;
import com.example.tour_service.Exception.NonTouristPositionException;
import com.example.tour_service.Model.Position;
import com.example.tour_service.Service.PositionService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tour-executions")
public class PositionController {
    private final PositionService positionService;
    private final JwtUtil jwtUtil;

    public PositionController(PositionService positionService, JwtUtil jwtUtil) {
        this.positionService = positionService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/{positionId}")
    public ResponseEntity<PositionDto> getPosition(@RequestHeader("Authorization") String authHeader, @PathVariable Long positionId) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);

        PositionDto positionDto = positionService.getPosition(userId, positionId);
        return ResponseEntity.ok(positionDto);
    }

    @PostMapping
    public ResponseEntity<PositionDto> createTourExecution(@RequestHeader("Authorization") String authHeader, @RequestBody CreatePositionDto dto) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            throw new NonTouristPositionException();
        }

        Position position = positionService.createPosition(userId, dto);
        return ResponseEntity.ok(new PositionDto(
                position.getId(),
                position.getTouristId(),
                position.getCurrentLongitude(),
                position.getCurrentLatitude()
        ));
    }

    @PutMapping("/{positionId}/update-position")
    public ResponseEntity<PositionDto> updatePositionOnTourExecution(@RequestHeader("Authorization") String authHeader, @PathVariable Long positionId, @RequestBody CurrentPositionDto dto) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            throw new NonTouristPositionException();
        }

        PositionDto positionDto = positionService.updatePosition(userId, positionId, dto);
        return ResponseEntity.ok(positionDto);
    }
}

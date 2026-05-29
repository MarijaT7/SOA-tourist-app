package com.example.tour_service.Controller;

import com.example.tour_service.Dto.TourDurationDto;
import com.example.tour_service.Service.TourDurationService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/tour-durations")
public class TourDurationController {

    private final TourDurationService tourDurationService;
    private final JwtUtil jwtUtil;

    public TourDurationController(TourDurationService tourDurationService, JwtUtil jwtUtil) {
        this.tourDurationService = tourDurationService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping
    public ResponseEntity<?> addDuration(@RequestHeader("Authorization") String authHeader,
                                         @RequestBody TourDurationDto dto) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"guide".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo vodiči mogu da definišu vreme obilaska.");
        }
        TourDurationDto saved = tourDurationService.addDuration(userId, dto);
        return ResponseEntity.ok(saved);
    }
    @GetMapping("/{tourId}")
    public ResponseEntity<List<TourDurationDto>> getDurations(@RequestHeader("Authorization") String authHeader,
                                                              @PathVariable Long tourId) {
        List<TourDurationDto> durations = tourDurationService.getDurationsForTour(tourId);
        return ResponseEntity.ok(durations);
    }

}

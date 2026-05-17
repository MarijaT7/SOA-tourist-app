package com.example.tour_service.Controller;
import com.example.tour_service.Dto.CreateKeyPointDto;
import com.example.tour_service.Dto.KeyPointDto;
import com.example.tour_service.Exception.NonGuideDeletingKeyPointException;
import com.example.tour_service.Exception.NonGuideUpdatingKeyPointException;
import com.example.tour_service.Model.KeyPoint;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Repository.TourRepository;
import com.example.tour_service.Service.KeyPointService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/keypoints")
public class KeyPointController {
    private final JwtUtil jwtUtil;
    private final KeyPointService keyPointService;
    private final TourRepository tourRepository;

    public KeyPointController(KeyPointService keyPointService, JwtUtil jwtUtil, TourRepository tourRepository){
        this.keyPointService = keyPointService;
        this.jwtUtil = jwtUtil;
        this.tourRepository = tourRepository;
    }

    //kreiranje kljucnih tacki
    @PostMapping("/create")
    public ResponseEntity<?> createKeyPoint(@RequestHeader("Authorization") String authHeader,
                                            @RequestBody CreateKeyPointDto dto){

        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);

        if (!"guide".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo vodiči mogu dodavati ključne tačke!");
        }

        //provera da li tura postoji
        Optional<Tour> tourOpt = tourRepository.findById(dto.getTourId());
        if (tourOpt.isEmpty()) {
            return ResponseEntity.status(404).body("Tura sa ID " + dto.getTourId() + " ne postoji!");
        }

        Tour tour = tourOpt.get();

        //provera da je korisnik zapravo autor te ture
        if (!tour.getAuthorId().equals(userId)) {
            return ResponseEntity.status(403).body("Samo autor može dodavati ključne tačke ovoj turi!");
        }

        KeyPoint kp = keyPointService.createKeyPoint(userId, dto);
        return ResponseEntity.ok(kp);
    }

    @PutMapping("/{keyPointId}")
    public ResponseEntity<KeyPointDto> updateKeyPoint(@RequestHeader("Authorization") String authHeader, @PathVariable Long keyPointId, @RequestBody KeyPointDto modifiedKeyPoint) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"guide".equalsIgnoreCase(role)) {
            throw new NonGuideUpdatingKeyPointException();
        }

        KeyPointDto keyPointDto = keyPointService.updateKeyPoint(userId, keyPointId, modifiedKeyPoint);
        return ResponseEntity.ok(keyPointDto);
    }

    @DeleteMapping("/{keyPointId}")
    public ResponseEntity<KeyPointDto> deleteKeyPoint(@RequestHeader("Authorization") String authHeader, @PathVariable Long keyPointId) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"guide".equalsIgnoreCase(role)) {
            throw new NonGuideDeletingKeyPointException();
        }

        KeyPointDto keyPointDto = keyPointService.deleteKeyPoint(userId, keyPointId);
        return ResponseEntity.ok(keyPointDto);
    }

    @GetMapping("/all/{tourId}")
    public ResponseEntity<List<KeyPointDto>> getKeyPoints(@RequestHeader("Authorization") String authHeader, @PathVariable Long tourId) {
        String token = authHeader.replace("Bearer ", "");
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);

        List<KeyPointDto> keyPointDtos = keyPointService.getKeyPointsForTour(userId, tourId);
        return ResponseEntity.ok(keyPointDtos);
    }
}

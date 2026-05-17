package com.example.tour_service.Controller;
import com.example.tour_service.Dto.CreateKeyPointDto;
import com.example.tour_service.Dto.KeyPointDto;
import com.example.tour_service.Model.KeyPoint;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Repository.TourRepository;
import com.example.tour_service.Service.KeyPointService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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

    /*
    Omogućiti crtanje ture na mapi. Tura se na mapi crta na osnovu njenih ključnih tačaka. Takođe, treba omogućiti kreiranje novih ključnih tačaka na mapi,
    kao i izmenu ili brisanje postojećih. Proces kreiranja i izmene mora da obuhvati korak u kojem se selektuje određena pozicija na mapi koja će predstavljati
    novu koordinatu određene ključne tačke.
     */
    @PutMapping("/{keyPointId}")
    public ResponseEntity<KeyPointDto> updateKeyPoint() {

        KeyPointDto keyPointDto;
        return ResponseEntity.ok(null);
    }

    @DeleteMapping("/{keyPointId}")
    public ResponseEntity<KeyPointDto> deleteKeyPoint() {
        KeyPointDto keyPointDto;
        return ResponseEntity.ok(null);
    }
}

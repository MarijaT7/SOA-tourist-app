package com.example.tour_service.Service;

import com.example.tour_service.Dto.CreateKeyPointDto;
import com.example.tour_service.Dto.KeyPointDto;
import com.example.tour_service.Exception.AuthorDeletesOthersTourKeyPointException;
import com.example.tour_service.Exception.AuthorModifiesOthersTourKeyPointException;
import com.example.tour_service.Exception.KeyPointNotFoundException;
import com.example.tour_service.Exception.TourNotFoundException;
import com.example.tour_service.Model.KeyPoint;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Repository.KeyPointRepository;
import com.example.tour_service.Repository.TourRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class KeyPointService {

    private final KeyPointRepository keyPointRepository;
    private final TourRepository tourRepository;
    private  final  TourService tourService;


    public KeyPointService(KeyPointRepository keyPointRepository, TourRepository tourRepository, @Lazy TourService tourService){
        this.keyPointRepository = keyPointRepository;
        this.tourRepository = tourRepository;
        this.tourService=tourService;
    }

    public KeyPoint createKeyPoint(Long userId, CreateKeyPointDto dto) {
        KeyPoint kp = new KeyPoint();
        kp.setTourId(dto.getTourId());
        kp.setName(dto.getName());
        kp.setDescription(dto.getDescription());
        kp.setImageUrl(dto.getImageUrl());
        kp.setLatitude(dto.getLatitude());
        kp.setLongitude(dto.getLongitude());

        KeyPoint saved= keyPointRepository.save(kp);
        //cuvam duzinu ture posle svake tacke

        long count= keyPointRepository.countByTourId(dto.getTourId());
        if (count>=2){
            tourService.recalculateTourLength(dto.getTourId());
        }

        return saved;
    }

    public KeyPointDto updateKeyPoint(Long userId, Long keyPointId, KeyPointDto modifiedKeyPoint) {
        KeyPoint keyPoint = keyPointRepository.findById(keyPointId).orElseThrow(() -> new KeyPointNotFoundException(keyPointId));

        // proverimo da li keypoint pripada nekoj turi i da li je to tura od ulogovanog korisnika
        Tour tour = tourRepository.findById(keyPoint.getTourId()).orElseThrow(() -> new TourNotFoundException(keyPoint.getTourId()));
        if (!Objects.equals(tour.getAuthorId(), userId)) {
            throw new AuthorModifiesOthersTourKeyPointException();
        }

        // tek sada menjamo samo odredjena polja
        // name, description, imageUrl, latitude, longitude
        if (modifiedKeyPoint.getName() != null) {
            keyPoint.setName(modifiedKeyPoint.getName());
        }
        if (modifiedKeyPoint.getDescription() != null) {
            keyPoint.setDescription(modifiedKeyPoint.getDescription());
        }
        if (modifiedKeyPoint.getImageUrl() != null) {
            keyPoint.setImageUrl(modifiedKeyPoint.getImageUrl());
        }
        if (modifiedKeyPoint.getLatitude() != null) {
            keyPoint.setLatitude(modifiedKeyPoint.getLatitude());
        }
        if (modifiedKeyPoint.getLongitude() != null) {
            keyPoint.setLongitude(modifiedKeyPoint.getLongitude());
        }
        // cuvanje u bazi
        keyPointRepository.save(keyPoint);
        // vracamo izmenjeni objekat
        return new KeyPointDto(
                keyPoint.getId(),
                keyPoint.getTourId(),
                keyPoint.getName(),
                keyPoint.getDescription(),
                keyPoint.getImageUrl(),
                keyPoint.getLatitude(),
                keyPoint.getLongitude()
        );
    }

    public KeyPointDto deleteKeyPoint(Long userId, Long keyPointId) {
        KeyPoint keyPoint = keyPointRepository.findById(keyPointId).orElseThrow(() -> new KeyPointNotFoundException(keyPointId));

        // proverimo da li keypoint pripada nekoj turi i da li je to tura od ulogovanog korisnika
        Tour tour = tourRepository.findById(keyPoint.getTourId()).orElseThrow(() -> new TourNotFoundException(keyPoint.getTourId()));
        if (!Objects.equals(tour.getAuthorId(), userId)) {
            throw new AuthorDeletesOthersTourKeyPointException();
        }

        // brisemo objekat
        keyPointRepository.delete(keyPoint);

        // vracamo stari objekat kao znak uspesnog brisanja
        return new KeyPointDto(
                keyPoint.getId(),
                keyPoint.getTourId(),
                keyPoint.getName(),
                keyPoint.getDescription(),
                keyPoint.getImageUrl(),
                keyPoint.getLatitude(),
                keyPoint.getLongitude()
        );
    }

    //ovo ako mi ikad budu trebale kljucne tacke za neku specificnu turu
    public List<KeyPointDto> getKeyPointsForTour(Long userId, Long tourId) {
        // proverimo da li keypoint pripada nekoj turi i da li je to tura od ulogovanog korisnika
        Tour tour = tourRepository.findById(tourId).orElseThrow(() -> new TourNotFoundException(tourId));

        List<KeyPoint> keyPoints = keyPointRepository.findByTourId(tourId);
        return keyPoints.stream()
                .map(KeyPointDto::fromKeyPoint)
                .collect(Collectors.toList());
    }
}

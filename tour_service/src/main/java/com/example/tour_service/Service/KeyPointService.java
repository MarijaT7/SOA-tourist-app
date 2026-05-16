package com.example.tour_service.Service;

import com.example.tour_service.Dto.CreateKeyPointDto;
import com.example.tour_service.Model.KeyPoint;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Repository.KeyPointRepository;
import com.example.tour_service.Repository.TourRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KeyPointService {

    private final KeyPointRepository keyPointRepository;
    private final TourRepository tourRepository;

    public KeyPointService(KeyPointRepository keyPointRepository, TourRepository tourRepository){
        this.keyPointRepository = keyPointRepository;
        this.tourRepository = tourRepository;
    }

    public KeyPoint createKeyPoint(Long userId, CreateKeyPointDto dto) {
        KeyPoint kp = new KeyPoint();
        kp.setTourId(dto.getTourId());
        kp.setName(dto.getName());
        kp.setDescription(dto.getDescription());
        kp.setImageUrl(dto.getImageUrl());
        kp.setLatitude(dto.getLatitude());
        kp.setLongitude(dto.getLongitude());

        return keyPointRepository.save(kp);
    }

    //ovo ako mi ikad budu trebale kljucne tacke za neku specificnu turu
    public List<KeyPoint> getKeyPointsForTour(Long tourId) {
        return keyPointRepository.findByTourId(tourId);
    }
}

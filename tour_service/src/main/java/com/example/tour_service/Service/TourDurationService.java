package com.example.tour_service.Service;

import com.example.tour_service.Dto.TourDurationDto;
import com.example.tour_service.Exception.TourNotFoundException;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Model.TourDuration;
import com.example.tour_service.Repository.TourDurationRepository;
import com.example.tour_service.Repository.TourRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TourDurationService {

    private final TourDurationRepository tourDurationRepository;
    private final TourRepository tourRepository;

    public TourDurationService(TourDurationRepository tourDurationRepository, TourRepository tourRepository) {
        this.tourDurationRepository = tourDurationRepository;
        this.tourRepository = tourRepository;
    }

    public TourDurationDto addDuration(Long userId, TourDurationDto dto){
        Tour tour = tourRepository.findById(dto.getTourId())
                .orElseThrow(() -> new TourNotFoundException(dto.getTourId()));

        if (!tour.getAuthorId().equals(userId)) {
            throw new RuntimeException("Nemate dozvolu da menjate ovu turu");
        }
        TourDuration duration=new TourDuration(dto.getTourId(), dto.getTransportType(), dto.getDurationMinutes());
        TourDuration saved= tourDurationRepository.save(duration);
        return new TourDurationDto(saved.getTourId(), saved.getTransportType(), saved.getDurationMinutes());
    }
    public List<TourDurationDto> getDurationsForTour(Long tourId) {
        return tourDurationRepository.findByTourId(tourId).stream()
                .map(d -> new TourDurationDto(d.getTourId(), d.getTransportType(), d.getDurationMinutes()))
                .collect(Collectors.toList());
    }
}

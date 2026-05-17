package com.example.tour_service.Service;

import com.example.tour_service.Dto.CreateTourExecutionDto;
import com.example.tour_service.Dto.CurrentPositionDto;
import com.example.tour_service.Dto.TourExecutionDto;
import com.example.tour_service.Exception.*;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Model.TourExecution;
import com.example.tour_service.Repository.TourExecutionRepository;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class TourExecutionService {
    private final TourExecutionRepository tourExecutionRepository;

    public TourExecutionService(TourExecutionRepository tourExecutionRepository) {
        this.tourExecutionRepository = tourExecutionRepository;
    }

    public TourExecutionDto getTourExecution(Long userId, Long tourExecutionId) {
        TourExecution tourExecution = tourExecutionRepository.findById(tourExecutionId).orElseThrow(() -> new TourExecutionNotFoundException(tourExecutionId));
        if (!Objects.equals(tourExecution.getTouristId(), userId)) {
            throw new TouristCanNotSeeOthersTourExecutionsException();
        }

        return new TourExecutionDto(
                tourExecution.getId(),
                tourExecution.getTourId(),
                tourExecution.getTouristId(),
                tourExecution.getCurrentLongitude(),
                tourExecution.getCurrentLatitude()
        );
    }

    public TourExecution createTourExecution(Long userId, CreateTourExecutionDto dto) {
        TourExecution tourExecution = new TourExecution();
        tourExecution.setTourId(dto.getTourId());
        tourExecution.setTouristId(userId);
        tourExecution.setCurrentLongitude(dto.getCurrentLongitude());
        tourExecution.setCurrentLatitude(dto.getCurrentLatitude());
        return tourExecutionRepository.save(tourExecution);
    }

    public TourExecutionDto updatePositionOnTourExecution(Long userId, Long tourExecutionId, CurrentPositionDto dto) {
        TourExecution tourExecution = tourExecutionRepository.findById(tourExecutionId).orElseThrow(() -> new TourExecutionNotFoundException(tourExecutionId));
        if (!Objects.equals(userId, tourExecution.getTouristId())) {
            throw new TouristCanNotUpdateOthersTourExecutionsException();
        }

        if (dto.getLatitude() != null) {
            tourExecution.setCurrentLatitude(dto.getLatitude());
        }
        if (dto.getLongitude() != null) {
            tourExecution.setCurrentLongitude(dto.getLongitude());
        }

        tourExecutionRepository.save(tourExecution);
        return new TourExecutionDto(
                tourExecution.getId(),
                tourExecution.getTourId(),
                tourExecution.getTouristId(),
                tourExecution.getCurrentLongitude(),
                tourExecution.getCurrentLatitude()
        );
    }
}

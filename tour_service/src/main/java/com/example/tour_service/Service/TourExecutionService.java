package com.example.tour_service.Service;

import com.example.tour_service.Dto.CurrentPositionDto;
import com.example.tour_service.Dto.TourExecutionEndedDto;
import com.example.tour_service.Enum.Status;
import com.example.tour_service.Enum.TourExecutionStatus;
import com.example.tour_service.Exception.*;
import com.example.tour_service.Model.*;
import com.example.tour_service.Repository.*;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.swing.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TourExecutionService {
    private final TourExecutionRepository tourExecutionRepository;
    private final TourRepository tourRepository;
    private final PositionRepository positionRepository;
    private final CompletedKeyPointRepository completedKeyPointRepository;
    private final TourPurchaseTokenRepository tourPurchaseTokenRepository;
    private final KeyPointRepository keyPointRepository;

    public TourExecutionService(TourExecutionRepository tourExecutionRepository, TourRepository tourRepository, PositionRepository positionRepository, CompletedKeyPointRepository completedKeyPointRepository, TourPurchaseTokenRepository tourPurchaseTokenRepository, KeyPointRepository keyPointRepository) {
        this.tourExecutionRepository = tourExecutionRepository;
        this.tourRepository = tourRepository;
        this.positionRepository = positionRepository;
        this.completedKeyPointRepository = completedKeyPointRepository;
        this.tourPurchaseTokenRepository = tourPurchaseTokenRepository;
        this.keyPointRepository = keyPointRepository;
    }

    @Transactional
    public TourExecution startTourExecution(Long userId, Long tourId, CurrentPositionDto currentPositionDto) {
        // proverimo da li tura sa datim id postoji
        Optional<Tour> tour = tourRepository.findById(tourId);
        if (tour.isEmpty()) {
            throw new TouristStartsNonExistingTourException(userId, tourId);
        }
        // proverimo da li je ovo kupljena tura, jer ako nije iskace greska
        Optional<TourPurchaseToken> tourPurchaseToken = tourPurchaseTokenRepository.findByTouristIdAndTourId(userId, tourId);
        if (tourPurchaseToken.isEmpty()) {
            throw new TouristStartsNonPurchasedTourException(userId, tourId);
        }
        // i proverimo da li je tura mozda u draft, jer ako jeste onda se ne moze pokrenuti
        if (tour.get().getStatus() == Status.DRAFT) {
            throw new TouristStartsDraftTourException(userId, tourId);
        }

        TourExecution tourExecution = new TourExecution();
        LocalDateTime currentTime = LocalDateTime.now();

        tourExecution.setTouristId(userId);
        tourExecution.setTourId(tourId);
        tourExecution.setStatus(TourExecutionStatus.ACTIVE);
        tourExecution.setStartDateTime(currentTime);
        tourExecution.setLastActivityDateTime(currentTime);

        // postavljanje pozicije
        Position position = new Position();
        position.setTouristId(userId);
        position.setCurrentLongitude(currentPositionDto.getLongitude());
        position.setCurrentLatitude(currentPositionDto.getLatitude());

        position = positionRepository.save(position);

        tourExecution.setPosition(position);

        return tourExecutionRepository.save(tourExecution);
    }

    public TourExecutionEndedDto completeTourExecution(Long userId, Long tourExecutionId, boolean completed) {
        TourExecution tourExecution = tourExecutionRepository.findById(tourExecutionId).orElseThrow(() -> new TourExecutionNotFoundException(tourExecutionId));
        LocalDateTime currentTime = LocalDateTime.now();

        if (!Objects.equals(tourExecution.getTouristId(), userId)) {
            throw new UserCompletesOthersTourExecution(tourExecutionId);
        }

        if (tourExecution.getStatus() != TourExecutionStatus.ACTIVE) {
            throw new TourExecutionAlreadyEndedException(tourExecutionId);
        }

        if (completed) {
            tourExecution.setStatus(TourExecutionStatus.COMPLETED);
            tourExecution.setCompletionDateTime(currentTime);
        }
        else {
            tourExecution.setStatus(TourExecutionStatus.ABANDONED);
            tourExecution.setAbandonmentDateTime(currentTime);
        }
        tourExecution.setLastActivityDateTime(currentTime);

        tourExecution = tourExecutionRepository.save(tourExecution);

        return new TourExecutionEndedDto(tourExecution.getId(), tourExecution.getTouristId(), tourExecution.getTourId(), tourExecution.getStatus());
    }

    @Transactional
    public TourExecution checkIfNearKeyPoint(Long userId, Long tourExecutionId, CurrentPositionDto currentPositionDto) {
        TourExecution tourExecution = tourExecutionRepository.findById(tourExecutionId).orElseThrow(() -> new TourExecutionNotFoundException(tourExecutionId));

        tourExecution.setLastActivityDateTime(LocalDateTime.now());

        if (!Objects.equals(tourExecution.getTouristId(), userId)) {
            throw new UserCompletesOthersTourExecution(tourExecutionId);
        }

        if (tourExecution.getStatus() != TourExecutionStatus.ACTIVE) {
            throw new TourExecutionAlreadyEndedException(tourExecutionId);
        }

        // vidimo da li smo u blizini neke kljucne tacke
        Set<Long> alreadyCompleted = tourExecution.getCompletedKeyPoints().stream().map(CompletedKeyPoint::getKeyPointId).collect(Collectors.toSet());
        if (keyPointRepository.findByTourIdOrderByIdAsc(tourExecution.getTourId()).isEmpty()) {
            throw new TourHasNoKeyPointsException(tourExecution.getTourId());
        }
        for (KeyPoint kp : keyPointRepository.findByTourIdOrderByIdAsc(tourExecution.getTourId())) {
            if (alreadyCompleted.contains(kp.getId())) continue;
            double distance = TourService.calculateDistanceKm(currentPositionDto.getLatitude(),
                                                              currentPositionDto.getLongitude(),
                                                              kp.getLatitude(),
                                                              kp.getLongitude());
            if (distance <= 0.01) {
                CompletedKeyPoint ckp = new CompletedKeyPoint();
                ckp.setTourExecution(tourExecution);
                ckp.setKeyPointId(kp.getId());
                ckp.setCompletionDateTime(LocalDateTime.now());
                ckp = completedKeyPointRepository.save(ckp);
                tourExecution.addCompletedKeyPoint(ckp);
                break;
            }
        }

        // ako je to bila poslednja kljucna tacka, onda se ovde zavrsava izvrsavanje ture
        if (tourExecution.getCompletedKeyPoints().size() == keyPointRepository.countByTourId(tourExecution.getTourId())) {
            completeTourExecution(userId, tourExecutionId, true);
            tourExecution = tourExecutionRepository.findById(tourExecutionId).orElseThrow(() -> new TourExecutionNotFoundException(tourExecutionId));
        }

        return tourExecutionRepository.save(tourExecution);
    }
}

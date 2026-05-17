package com.example.tour_service.Service;

import com.example.tour_service.Dto.CreatePositionDto;
import com.example.tour_service.Dto.CurrentPositionDto;
import com.example.tour_service.Dto.PositionDto;
import com.example.tour_service.Exception.*;
import com.example.tour_service.Model.Position;
import com.example.tour_service.Repository.PositionRepository;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class PositionService {
    private final PositionRepository positonRepository;

    public PositionService(PositionRepository positionRepository) {
        this.positonRepository = positionRepository;
    }

    public PositionDto getPosition(Long userId, Long positionId) {
        Position position = positonRepository.findById(positionId).orElseThrow(() -> new PositionNotFoundException(positionId));
        if (!Objects.equals(position.getTouristId(), userId)) {
            throw new TouristCanNotSeeOthersPositionsException();
        }

        return new PositionDto(
                position.getId(),
                position.getTouristId(),
                position.getCurrentLongitude(),
                position.getCurrentLatitude()
        );
    }

    public Position createPosition(Long userId, CreatePositionDto dto) {
        Position position = new Position();
        position.setTouristId(userId);
        position.setCurrentLongitude(dto.getCurrentLongitude());
        position.setCurrentLatitude(dto.getCurrentLatitude());
        return positonRepository.save(position);
    }

    public PositionDto updatePosition(Long userId, Long positionId, CurrentPositionDto dto) {
        Position position = positonRepository.findById(positionId).orElseThrow(() -> new PositionNotFoundException(positionId));
        if (!Objects.equals(userId, position.getTouristId())) {
            throw new TouristCanNotUpdateOthersPositionsException();
        }

        if (dto.getLatitude() != null) {
            position.setCurrentLatitude(dto.getLatitude());
        }
        if (dto.getLongitude() != null) {
            position.setCurrentLongitude(dto.getLongitude());
        }

        positonRepository.save(position);
        return new PositionDto(
                position.getId(),
                position.getTouristId(),
                position.getCurrentLongitude(),
                position.getCurrentLatitude()
        );
    }
}

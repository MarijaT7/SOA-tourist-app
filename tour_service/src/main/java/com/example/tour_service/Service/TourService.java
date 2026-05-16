package com.example.tour_service.Service;

import com.example.tour_service.Dto.CreateTourDto;
import com.example.tour_service.Enum.Status;
import com.example.tour_service.Model.Tag;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Repository.TagRepository;
import com.example.tour_service.Repository.TourRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class TourService {
    private final TourRepository tourRepository;
    private final TagRepository tagRepository;

    public TourService(TourRepository tourRepository, TagRepository tagRepository){
        this.tourRepository = tourRepository;
        this.tagRepository = tagRepository;
    }

    public Optional<Tour> createTour(Long userId, String role, CreateTourDto createTourDto){
        Tour tour = new Tour();
        tour.setAuthorId(userId);
        tour.setTitle(createTourDto.getTitle());
        tour.setDescription(createTourDto.getDescription());
        tour.setDifficulty(createTourDto.getDifficulty());
        tour.setStatus(Status.DRAFT);
        tour.setPrice(0.0);
        tour.setCreatedAt(LocalDateTime.now());

        //obrada tagova mora na sledeci nacin
        //prolazim kroz unete tagove
        //pronalazim u bazi ili kreiram novi!
        //to radim kako bi sve ture sa npr tagom "Istorija" bile grupisane preko nje
        Set<Tag> tagEntities = new HashSet<>();
        for(String tagName : createTourDto.getTags()){
            Tag tag = tagRepository.findByTagName(tagName).orElseGet(
                    () -> {
                        Tag newTag = new Tag();
                        newTag.setTagName(tagName);
                        return tagRepository.save(newTag);
                    }
            );
            tagEntities.add(tag);
        }
        tour.setTags(tagEntities);
        return Optional.of(tourRepository.save(tour));
    }

    public List<Tour> getMyTours(Long userId){
        List<Tour> tours = new ArrayList<>();
        tours = tourRepository.getToursByAuthorId(userId);
        return tours;
    }
}

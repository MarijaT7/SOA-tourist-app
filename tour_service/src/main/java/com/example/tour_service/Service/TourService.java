package com.example.tour_service.Service;

import com.example.stakeholders_service.grpc.UserProfileResponse;
import com.example.tour_service.Dto.*;
import com.example.tour_service.Enum.Status;
import com.example.tour_service.Exception.TourNotFoundException;
import com.example.tour_service.Exception.TourPublishValidationException;
import com.example.tour_service.Grpc.StakeholdersGrpcClient;
import com.example.tour_service.Model.KeyPoint;
import com.example.tour_service.Model.Tag;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Model.TourPurchaseToken;
import com.example.tour_service.Repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TourService {
    private final TourRepository tourRepository;
    private final TagRepository tagRepository;
    private final KeyPointRepository keyPointRepository;
    private  final TourDurationRepository tourDurationRepository;
    private final TourPurchaseTokenRepository tourPurchaseTokenRepository;

    private final StakeholdersGrpcClient stakeholdersGrpcClient;

    public TourService(TourRepository tourRepository, TagRepository tagRepository,
                       KeyPointRepository keyPointRepository, TourDurationRepository tourDurationRepository,
                       TourPurchaseTokenRepository tourPurchaseTokenRepository,
                       StakeholdersGrpcClient stakeholdersGrpcClient){
        this.tourRepository = tourRepository;
        this.tagRepository = tagRepository;
        this.keyPointRepository=keyPointRepository;
        this.tourDurationRepository=tourDurationRepository;
        this.tourPurchaseTokenRepository = tourPurchaseTokenRepository;
        this.stakeholdersGrpcClient = stakeholdersGrpcClient;
    }

    // Metoda za kreiranje nove ture
    // GRPC deo : Pre kreiranja ture proveravam informacije o korisniku

    public Optional<Tour> createTour(Long userId, String role, CreateTourDto createTourDto){

        // Verifikacija korisnika preko gRPC
        System.out.println("[Tour Service] Verifikujem korisnika ID=" + userId + " preko gRPC...");
        UserProfileResponse userProfile = stakeholdersGrpcClient.getUserProfile(userId);

        if (userProfile == null || !userProfile.getSuccess()) {
            System.err.println("[Tour Service] Korisnik nije pronađen!!!!! Greška: " +
                    (userProfile != null ? userProfile.getMessage() : "Nema odgovora"));
            return Optional.empty();
        }

        System.out.println("[Tour Service] Korisnik pronađen: " +
                userProfile.getFirstName() + " " + userProfile.getLastName());

        // E kada je to uspesno proslo, bacam se na kreiranje ture
        Tour tour = new Tour();
        tour.setAuthorId(userId);
        tour.setTitle(createTourDto.getTitle());
        tour.setDescription(createTourDto.getDescription());
        tour.setDifficulty(createTourDto.getDifficulty());
        tour.setStatus(Status.DRAFT);
        tour.setPrice(0.0);
        tour.setCreatedAt(LocalDateTime.now());
        tour.setPrice(createTourDto.getPrice());
        tour.setLengthInKm(0.0);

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
        Tour savedTour = tourRepository.save(tour);
        System.out.println("[Tour Service] Tura kreirana: ID=" + savedTour.getId());
        return Optional.of(savedTour);
    }

    public List<Tour> getMyTours(Long userId){
        List<Tour> tours = new ArrayList<>();
        tours = tourRepository.getToursByAuthorId(userId);
        return tours;
    }

    // Marijina nova metoda
    // Preuzimanje ture sa korisnikovim informacijama
    public Map<String, Object> getTourWithUserInfo(Long tourId) {
        Optional<Tour> tourOpt = tourRepository.findById(tourId);
        if (tourOpt.isEmpty()) {
            return null;
        }
        Tour tour = tourOpt.get();

        // Preuzimam informacije o autoru, preko gRPC
        UserProfileResponse author = stakeholdersGrpcClient.getUserProfile(tour.getAuthorId());

        if (author == null || !author.getSuccess()) {
            return null;
        }

        // Kombinujemm tour i user podatke
        Map<String, Object> result = new HashMap<>();
        result.put("tour", tour);
        result.put("author", author);

        return result;
    }


    //racuna duzinu ture, poziva se posle kreiranja svake od kljucnih tacaka
    public  void recalculateTourLength(Long tourId){
        Tour tour= tourRepository.findById(tourId).orElseThrow(() -> new TourNotFoundException(tourId));
        List<KeyPoint> keyPoints = keyPointRepository.findByTourId(tourId).stream()
                .sorted(Comparator.comparing(KeyPoint::getId))
                .collect(Collectors.toList());

        if(keyPoints.size()<2){
            tour.setLengthInKm(0.0);
        }else {
            double total=0.0;
            for(int i=0; i<keyPoints.size()-1; i++){
                KeyPoint from= keyPoints.get(i);
                KeyPoint to= keyPoints.get(i+1);
                total+= calculateDistanceKm(from.getLatitude(), from.getLongitude(), to.getLatitude(), to.getLongitude());
            }
            tour.setLengthInKm(Math.round(total*100.0)/100.0);

        }
        tourRepository.save(tour);
    }

    //haversajnova formula za racunanje udaljenosti dve tacke na mapi
    public static double calculateDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /*
    Tura se objavljuje ako su ispunjeni svi uslovi:
    1.Popunjeni su osnovni podaci (naziv, opis, tezina, tagovi)
    2. Ima bar 2 kljucne tacke
    3. Jedno vreme obilaska po tipu prevoza
     */
    public Tour publishTour(Long userId, Long tourId) {
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> new TourNotFoundException(tourId));

        if (!tour.getAuthorId().equals(userId)) {
            throw new RuntimeException("Nemate dozvolu da objavljujete ovu turu");
        }

        // Uslov 1: osnovni podaci
        if (tour.getTitle() == null || tour.getTitle().isBlank()
                || tour.getDescription() == null || tour.getDescription().isBlank()
                || tour.getDifficulty() == null
                || tour.getTags() == null || tour.getTags().isEmpty()) {
            throw new TourPublishValidationException();
        }

        // Uslov 2: bar 2 ključne tačke
        List<KeyPoint> keyPoints = keyPointRepository.findByTourId(tourId);
        if (keyPoints.size() < 2) {
            throw new TourPublishValidationException();
        }

        // Uslov 3: bar jedno vreme obilaska
        long durationCount = tourDurationRepository.countByTourId(tourId);
        if (durationCount == 0) {
            throw new TourPublishValidationException();
        }

        tour.setStatus(Status.PUBLISHED);
        tour.setPublishedAt(LocalDateTime.now());
        tour.setArchivedAt(null); // resetujemo ako je bila arhivirana ranije
        return tourRepository.save(tour);
    }

    //arhiviranje ture
    public Tour archiveTour(Long userId, Long tourId) {
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> new TourNotFoundException(tourId));

        if (!tour.getAuthorId().equals(userId)) {
            throw new RuntimeException("Nemate prava da arhivirate turu");
        }

        if (tour.getStatus() != Status.PUBLISHED) {
            throw new TourPublishValidationException();
        }

        tour.setStatus(Status.ARCHIVED);
        tour.setArchivedAt(LocalDateTime.now());
        return tourRepository.save(tour);
    }

    //ponovna objava ture
    public Tour reactivateTour(Long userId, Long tourId) {
        Tour tour = tourRepository.findById(tourId)
                .orElseThrow(() -> new TourNotFoundException(tourId));

        if (!tour.getAuthorId().equals(userId)) {
            throw new RuntimeException("Nemate prava da ponovo objavite turu");
        }

        if (tour.getStatus() != Status.ARCHIVED) {
            throw new TourPublishValidationException();
        }

        tour.setStatus(Status.PUBLISHED);
        tour.setArchivedAt(null);
        // publishedAt ostaje originalni datum objave
        return tourRepository.save(tour);
    }
    /*
    * Objavljene ture za turistu, sadrzi samo prvu kljucnu tacku
    * */
    public List<TourPreviewDto> getPublishedToursForTourist() {
        List<Tour> publishedTours = tourRepository.findByStatus(Status.PUBLISHED);

        return publishedTours.stream().map(tour -> {

            List<KeyPoint> keyPoints = keyPointRepository.findByTourId(tour.getId());
            KeyPointDto firstKeyPoint = keyPoints.stream()
                    .min(Comparator.comparing(KeyPoint::getId))
                    .map(KeyPointDto::fromKeyPoint)
                    .orElse(null);

            Set<String> tagNames = tour.getTags().stream()
                    .map(Tag::getTagName)
                    .collect(Collectors.toSet());

            List<TourDurationDto> durations = tourDurationRepository.findByTourId(tour.getId()).stream()
                    .map(d -> new TourDurationDto(d.getTourId(), d.getTransportType(), d.getDurationMinutes()))
                    .collect(Collectors.toList());

            return new TourPreviewDto(
                    tour.getId(),
                    tour.getTitle(),
                    tour.getDescription(),
                    tour.getDifficulty(),
                    tagNames,
                    tour.getLengthInKm(),
                    tour.getPublishedAt(),
                    durations,
                    firstKeyPoint
            );
        }).collect(Collectors.toList());
    }

    public List<Tour> getPurchasedTours(Long userId) {
        List<TourPurchaseToken> tokenPurchases = tourPurchaseTokenRepository.findByTouristId(userId);
        List<Long> tourIds = tokenPurchases.stream().map(TourPurchaseToken::getTourId).toList();
        return tourRepository.findAllById(tourIds);
    }
}

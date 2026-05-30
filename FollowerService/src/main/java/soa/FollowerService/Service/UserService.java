package soa.FollowerService.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import soa.FollowerService.DTO.PostDTO;
import soa.FollowerService.DTO.RecommendedUserDTO;
import soa.FollowerService.Model.User;
import soa.FollowerService.Repository.UserRepository;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
            .configure(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
    public UserService(UserRepository userRepository){
        this.userRepository=userRepository;
    }

    @Transactional
    public List<PostDTO> follow(Long followerId, String username, Long followeeId) {
        userRepository.findUserByCustomId(followerId)
                .orElseGet(() -> {
                    User u = new User();
                    u.setUserId(followerId);
                    u.setUsername(username);
                    return userRepository.save(u);
                });

        userRepository.findUserByCustomId(followeeId)
                .orElseGet(() -> {
                    String foloweeUsername= fetchUsername(followeeId);
                    User drugi = new User();
                    drugi.setUserId(followeeId);
                    drugi.setUsername(foloweeUsername);
                    return userRepository.save(drugi);
                });
        userRepository.createFollowRelationship(followerId, followeeId);
        return fetchPostsByUser(followeeId);

    }
    private RecommendedUserDTO fetchUserProfile(Long userId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://stakeholder-service:8081/internal/users/tourists/" + userId))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Failed to fetch profile");
            }

            return objectMapper.readValue(response.body(), RecommendedUserDTO.class);

        } catch (Exception e) {
            throw new RuntimeException("Error calling stakeholder service: " + e.getMessage());
        }
    }
    public boolean isFollowing(Long followerId, Long followeeId) {
        return userRepository.findUserByCustomId(followerId).isPresent() &&
                userRepository.findFollowing(followerId)
                        .stream()
                        .anyMatch(u -> u.getUserId().equals(followeeId));
    }
    private List<PostDTO> fetchPostsByUser(Long userId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://blog-service:8080/api/blogpost/user/" + userId))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("Fetching posts for userId: " + userId);
            System.out.println("Response status: " + response.statusCode());
            System.out.println("Response body: " + response.body());
            if (response.statusCode() == 404) {
                return List.of();
            }
            if (response.statusCode() != 200) {
                throw new RuntimeException("Failed to fetch posts");
            }

            return objectMapper.readValue(
                    response.body(),
                    new TypeReference<List<PostDTO>>() {}
            );

        } catch (Exception e) {
            throw new RuntimeException("Error calling blog service: " + e.getMessage());
        }
    }

    public List<RecommendedUserDTO> recommend(Long userId) {
        return userRepository.recommendUserIds(userId)
                .stream()
                .filter(id -> id != null)
                .map(id -> {
                    RecommendedUserDTO profile = fetchUserProfile(id);

                    RecommendedUserDTO dto = new RecommendedUserDTO();
                    dto.setUserId(id);
                    dto.setUsername(profile.getUsername());
                    dto.setFirstName(profile.getFirstName());
                    dto.setLastName(profile.getLastName());
                    dto.setProfileImage(profile.getProfileImage());
                    dto.setBiography(profile.getBiography());
                    dto.setMotto(profile.getMotto());

                    return dto;
                })
                .toList();
    }
    private String fetchUsername(Long userId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://stakeholder-service:8081/internal/users/username/" + userId))
                    .GET()
                    .build();

            HttpResponse<String> response =
                    httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Failed to fetch username");
            }

            return response.body();

        } catch (Exception e) {
            throw new RuntimeException("Error calling stakeholder service: " + e.getMessage());
        }
    }
}

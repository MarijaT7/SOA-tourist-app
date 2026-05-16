package soa.FollowerService.Service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import soa.FollowerService.Model.User;
import soa.FollowerService.Repository.UserRepository;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository=userRepository;
    }

    @Transactional
    public void follow(Long followerId, String username, Long followeeId) {
        userRepository.findUserByCustomId(followerId)
                .orElseGet(() -> {
                    User u = new User();
                    u.setUserId(followerId);
                    u.setUsername(username);
                    return userRepository.save(u);
                });

        // izmeniti kad budem mogla da pristupim bazi korisnika
        userRepository.findUserByCustomId(followeeId)
                .orElseThrow(() -> new RuntimeException("Followee not found"));

        userRepository.createFollowRelationship(followerId, followeeId);
    }

    public boolean isFollowing(Long followerId, Long followeeId) {
        return userRepository.findUserByCustomId(followerId).isPresent() &&
                userRepository.findFollowing(followerId)
                        .stream()
                        .anyMatch(u -> u.getUserId().equals(followeeId));
    }

    public List<User> recommend(Long userId) {
        return userRepository.recommendUsers(userId);
    }
}

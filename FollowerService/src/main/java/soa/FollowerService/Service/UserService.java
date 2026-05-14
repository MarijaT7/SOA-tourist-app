package soa.FollowerService.Service;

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

    public void follow(Long followerId, Long followeeId){
        User follower = userRepository.findById(followerId).orElseThrow();
        User followee = userRepository.findById(followeeId).orElseThrow();
        follower.getFollowing().add(followee);
        userRepository.save(follower);
    }

    public boolean isFollowing(Long followerId, Long followeeId) {
        return userRepository.existsById(followerId) &&
                userRepository.findFollowing(followerId)
                        .stream()
                        .anyMatch(u -> u.getId().equals(followeeId));
    }

    public List<User> recommend(Long userId) {
        return userRepository.recommendUsers(userId);
    }
}

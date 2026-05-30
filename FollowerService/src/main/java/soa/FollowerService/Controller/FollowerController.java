package soa.FollowerService.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import soa.FollowerService.DTO.PostDTO;
import soa.FollowerService.DTO.RecommendedUserDTO;
import soa.FollowerService.Model.User;
import soa.FollowerService.Service.UserService;
import soa.FollowerService.Utils.JwtUtil;

import java.util.List;

@RestController
@RequestMapping("/followers")
public class FollowerController {

    private final JwtUtil jwtUtil;
    private final UserService followerService;

    public FollowerController(JwtUtil jwtUtil, UserService followerService) {
        this.jwtUtil = jwtUtil;
        this.followerService = followerService;
    }

    @PostMapping("/follow/{id}")
    public ResponseEntity<List<PostDTO>> follow(@PathVariable Long id,
                                                @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.replace("Bearer ", "");

        Long userId = jwtUtil.getUserId(token);
        String username = jwtUtil.getUsername(token);

        List<PostDTO> posts=followerService.follow(userId, username, id);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/recommendations")
    public List<RecommendedUserDTO> recommend(@RequestHeader("Authorization") String authHeader) {


        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid Authorization header");
        }

        String token = authHeader.replace("Bearer ", "").trim();

        Long userId = jwtUtil.getUserId(token);

        return followerService.recommend(userId);
    }

   @GetMapping("/is-following/{id}")
    public boolean isFollowing(@PathVariable Long id,
                               @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.replace("Bearer ", "");

        Long userId = jwtUtil.getUserId(token);

        return followerService.isFollowing(userId, id);
    }
}

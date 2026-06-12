package soa.FollowerService.Controller;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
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
    private final Tracer tracer;


    public FollowerController(JwtUtil jwtUtil, UserService followerService, Tracer tracer) {
        this.jwtUtil = jwtUtil;
        this.followerService = followerService;
        this.tracer=tracer;
    }

    @PostMapping("/follow/{id}")
    public ResponseEntity<List<PostDTO>> follow(@PathVariable Long id,
                                                @RequestHeader("Authorization") String authHeader) {

        Span span = tracer.nextSpan().name("follower-follow").start();
        try (Tracer.SpanInScope ws = tracer.withSpan(span)) {
        String token = authHeader.replace("Bearer ", "");

        Long userId = jwtUtil.getUserId(token);
        String username = jwtUtil.getUsername(token);
            span.tag("userId", String.valueOf(userId));
            span.tag("targetId", String.valueOf(id));

        List<PostDTO> posts=followerService.follow(userId, username, id);
        return ResponseEntity.ok(posts);
        } catch (Exception e) {
            span.error(e);
            throw e;
        } finally {
            span.end();
        }
    }

    @GetMapping("/recommendations")
    public List<RecommendedUserDTO> recommend(@RequestHeader("Authorization") String authHeader) {

        Span span = tracer.nextSpan().name("follower-recommendations").start();
        try (Tracer.SpanInScope ws = tracer.withSpan(span)) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid Authorization header");
        }

        String token = authHeader.replace("Bearer ", "").trim();

        Long userId = jwtUtil.getUserId(token);
            span.tag("userId", String.valueOf(userId));

        return followerService.recommend(userId);
        } catch (Exception e) {
            span.error(e);
            throw e;
        } finally {
            span.end();
        }
    }

   @GetMapping("/is-following/{id}")
    public boolean isFollowing(@PathVariable Long id,
                               @RequestHeader("Authorization") String authHeader) {

       Span span = tracer.nextSpan().name("follower-is-following").start();
       try (Tracer.SpanInScope ws = tracer.withSpan(span)) {
        String token = authHeader.replace("Bearer ", "");

        Long userId = jwtUtil.getUserId(token);
           span.tag("userId", String.valueOf(userId));
           span.tag("targetId", String.valueOf(id));
        return followerService.isFollowing(userId, id);
       } catch (Exception e) {
           span.error(e);
           throw e;
       } finally {
           span.end();
       }
    }
}

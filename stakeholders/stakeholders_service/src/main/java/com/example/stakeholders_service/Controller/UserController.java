package com.example.stakeholders_service.Controller;

import com.example.stakeholders_service.Dto.UserProfileDTO;
import com.example.stakeholders_service.Service.UserService;
import com.example.stakeholders_service.Utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.tomcat.util.http.parser.Authorization;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    //konstruktor
    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    //prikaz profila
    @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getProfile( @RequestHeader("Authorization") String authHeader ) {
        String token = authHeader.replace("Bearer ", " ");
        Long userId = jwtUtil.extractUserId(token);
        UserProfileDTO profile = userService.getProfile(userId);
        return ResponseEntity.ok(profile);
    }

    //izmena profila
    @PutMapping("profile")
    public ResponseEntity<UserProfileDTO> modifyProfile(@RequestHeader("Authorization") String authHeader , @RequestBody UserProfileDTO userProfileDTO){
        String token = authHeader.replace("Bearer ", " ");
        Long userId = jwtUtil.extractUserId(token);
        UserProfileDTO updatedProfile = userService.modifyProfile(userId, userProfileDTO);
        return ResponseEntity.ok(updatedProfile);
    }


}

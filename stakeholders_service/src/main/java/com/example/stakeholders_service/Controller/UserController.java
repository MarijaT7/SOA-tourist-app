package com.example.stakeholders_service.Controller;

import com.example.stakeholders_service.Dto.AdminUserProfileDTO;
import com.example.stakeholders_service.Dto.UserProfileDTO;
import com.example.stakeholders_service.Service.UserService;
import com.example.stakeholders_service.Utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.tomcat.util.http.parser.Authorization;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    // Konstruktor
    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    // 2. Pregledanje svih naloga od strane admina
    @GetMapping("/all")
    public ResponseEntity<List<AdminUserProfileDTO>> getAllProfiles(@RequestHeader("Authorization") String authHeader ) {
        String token = authHeader.replace("Bearer ", " ");
        Long userId = jwtUtil.extractUserId(token);
        List<AdminUserProfileDTO> profiles = userService.getAllProfiles(userId);
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/all/{userId}")
    public ResponseEntity<AdminUserProfileDTO> getAllProfiles(@RequestHeader("Authorization") String authHeader, @PathVariable Long userId) {
        String token = authHeader.replace("Bearer ", " ");
        Long adminId = jwtUtil.extractUserId(token);
        AdminUserProfileDTO profile = userService.getProfileForAdmin(adminId, userId);
        return ResponseEntity.ok(profile);
    }

    // 3. Blokiranje korisnika od strane admina
    @PatchMapping("/block/{userId}")
    public ResponseEntity<AdminUserProfileDTO> blockProfile(@RequestHeader("Authorization") String authHeader, @PathVariable Long userId){
        String token = authHeader.replace("Bearer ", " ");
        Long adminId = jwtUtil.extractUserId(token);
        AdminUserProfileDTO updatedProfile = userService.blockProfile(adminId, userId);
        return ResponseEntity.ok(updatedProfile);
    }

    // 4. Prikaz sopstvenog profila
    @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getProfile( @RequestHeader("Authorization") String authHeader ) {
        String token = authHeader.replace("Bearer ", " ");
        Long userId = jwtUtil.extractUserId(token);
        UserProfileDTO profile = userService.getProfile(userId);
        return ResponseEntity.ok(profile);
    }

    // 5. Izmena profila
    @PatchMapping("/profile")
    public ResponseEntity<UserProfileDTO> modifyProfile(@RequestHeader("Authorization") String authHeader , @RequestBody UserProfileDTO userProfileDTO){
        String token = authHeader.replace("Bearer ", " ");
        Long userId = jwtUtil.extractUserId(token);
        UserProfileDTO updatedProfile = userService.modifyProfile(userId, userProfileDTO);
        return ResponseEntity.ok(updatedProfile);
    }
}

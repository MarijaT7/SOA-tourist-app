package com.example.stakeholders_service.Controller;

import com.example.stakeholders_service.Dto.AdminUserProfileDTO;
import com.example.stakeholders_service.Dto.InternalUserProfileDTO;
import com.example.stakeholders_service.Dto.UserProfileDTO;
import com.example.stakeholders_service.Service.UserService;
import com.example.stakeholders_service.Utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.tomcat.util.http.parser.Authorization;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.example.stakeholders_service.Dto.AuthSyncDTO;
import org.springframework.http.HttpStatus;

@RestController
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    // Konstruktor
    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    // 2. Pregledanje svih naloga od strane admina
    @GetMapping("/api/users/all")
    public ResponseEntity<List<AdminUserProfileDTO>> getAllProfiles(@RequestHeader("Authorization") String authHeader ) {
        String token = extractToken(authHeader);
        Long userId = jwtUtil.extractUserId(token);
        List<AdminUserProfileDTO> profiles = userService.getAllProfiles(userId);
        return ResponseEntity.ok(profiles);
    }

    @GetMapping("/api/users/all/{userId}")
    public ResponseEntity<AdminUserProfileDTO> getAllProfiles(@RequestHeader("Authorization") String authHeader, @PathVariable Long userId) {
        String token = extractToken(authHeader);
        Long adminId = jwtUtil.extractUserId(token);
        AdminUserProfileDTO profile = userService.getProfileForAdmin(adminId, userId);
        return ResponseEntity.ok(profile);
    }

    // 3. Blokiranje korisnika od strane admina
    @PatchMapping("/api/users/block/{userId}")
    public ResponseEntity<AdminUserProfileDTO> blockProfile(@RequestHeader("Authorization") String authHeader, @PathVariable Long userId) {
        String token = extractToken(authHeader);
        Long adminId = jwtUtil.extractUserId(token);
        AdminUserProfileDTO updatedProfile = userService.blockProfile(adminId, userId);
        return ResponseEntity.ok(updatedProfile);
    }

    @PatchMapping("/api/users/unblock/{userId}")
    public ResponseEntity<AdminUserProfileDTO> unblockProfile(@RequestHeader("Authorization") String authHeader, @PathVariable Long userId) {
        String token = extractToken(authHeader);
        Long adminId = jwtUtil.extractUserId(token);
        AdminUserProfileDTO updatedProfile = userService.unblockProfile(adminId, userId);
        return ResponseEntity.ok(updatedProfile);
    }

    // 4. Prikaz sopstvenog profila
    @GetMapping("/api/users/profile")
    public ResponseEntity<UserProfileDTO> getProfile( @RequestHeader("Authorization") String authHeader ) {
        String token = extractToken(authHeader);
        Long userId = jwtUtil.extractUserId(token);
        UserProfileDTO profile = userService.getProfile(userId);
        return ResponseEntity.ok(profile);
    }

    // 5. Izmena profila
    @PatchMapping("/api/users/profile")
    public ResponseEntity<UserProfileDTO> modifyProfile(@RequestHeader("Authorization") String authHeader, @RequestBody UserProfileDTO userProfileDTO) {
        String token = extractToken(authHeader);
        Long userId = jwtUtil.extractUserId(token);
        UserProfileDTO updatedProfile = userService.modifyProfile(userId, userProfileDTO);
        return ResponseEntity.ok(updatedProfile);
    }

    // DODATAK: Prikaz svih turista iz baze
    @GetMapping("/internal/users/tourists")
    public ResponseEntity<List<InternalUserProfileDTO>> getTourists(@RequestHeader("Authorization") String authHeader) {
        String token = extractToken(authHeader);
        Long userId = jwtUtil.extractUserId(token);
        List<InternalUserProfileDTO> profiles = userService.getTouristsProfiles(userId);
        return ResponseEntity.ok(profiles);
    }

    // DODATAK: Prikaz odredjenog turiste po id
    @GetMapping("/internal/users/tourists/{touristId}")
    public ResponseEntity<InternalUserProfileDTO> getTouristsProfile(@PathVariable Long touristId) {
        InternalUserProfileDTO profile = userService.getTouristsProfileInternal(touristId);
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/api/users/internal/create")
    public ResponseEntity<Void> createUserFromAuth(@RequestBody AuthSyncDTO dto) {
        userService.createFromAuth(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/internal/users/username/{userId}")
    public ResponseEntity<String> getUsername(@PathVariable Long userId) {
        String username = userService.getUsernameById(userId);
        return ResponseEntity.ok(username);
    }

    private String extractToken(String authHeader) {
        if (authHeader == null) {
            return "";
        }

        if (authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return authHeader;
    }
}

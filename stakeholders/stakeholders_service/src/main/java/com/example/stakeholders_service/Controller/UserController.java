package com.example.stakeholders_service.Controller;

import com.example.stakeholders_service.Dto.UserProfileDTO;
import com.example.stakeholders_service.Service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    //konstruktor
    public UserController(UserService userService) {
        this.userService = userService;
    }

    //prikaz profila
    @GetMapping("/{id}/profile")
    public ResponseEntity<UserProfileDTO> getProfile(@PathVariable Long id) {
        UserProfileDTO profile = userService.getProfile(id);
        return ResponseEntity.ok(profile);
    }

    //izmena profila
    @PutMapping("/{id}/profile")
    public ResponseEntity<UserProfileDTO> modifyProfile(@PathVariable Long id, @RequestBody UserProfileDTO userProfileDTO){
        UserProfileDTO updatedProfile = userService.modifyProfile(id, userProfileDTO);
        return ResponseEntity.ok(updatedProfile);
    }


}

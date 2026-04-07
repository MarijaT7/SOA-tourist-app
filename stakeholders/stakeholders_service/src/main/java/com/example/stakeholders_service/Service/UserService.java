package com.example.stakeholders_service.Service;

import com.example.stakeholders_service.Dto.UserProfileDTO;
import com.example.stakeholders_service.Exception.AdminProfileAccessException;
import com.example.stakeholders_service.Exception.UserNotFoundException;
import com.example.stakeholders_service.Model.Role;
import com.example.stakeholders_service.Model.User;
import com.example.stakeholders_service.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    public final UserRepository userRepository;

    //konstruktor
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    //metoda za pregled profila korisnika
    public UserProfileDTO getProfile(Long id){
        User user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        if(user.getRole() == Role.ADMIN){
            //admini ne mogu da gledaju svoj profil
            throw new AdminProfileAccessException();
        }
        return new UserProfileDTO(
                user.getFirstName(),
                user.getLastName(),
                user.getProfileImage(),
                user.getBiography(),
                user.getMotto()
        );
    }
}

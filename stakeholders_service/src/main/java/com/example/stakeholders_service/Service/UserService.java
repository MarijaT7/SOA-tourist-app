package com.example.stakeholders_service.Service;

import com.example.stakeholders_service.Dto.AdminUserProfileDTO;
import com.example.stakeholders_service.Dto.InternalUserProfileDTO;
import com.example.stakeholders_service.Dto.UserProfileDTO;
import com.example.stakeholders_service.Exception.*;
import com.example.stakeholders_service.Model.Role;
import com.example.stakeholders_service.Model.User;
import com.example.stakeholders_service.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import com.example.stakeholders_service.Dto.AuthSyncDTO;

@Service
public class UserService {
    public final UserRepository userRepository;

    // konstruktor
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // metoda kojom admin mogu da vide sve profile korisnika osim drugih admina
    public List<AdminUserProfileDTO> getAllProfiles(Long id){
        User user = userRepository.findByUserId(id).orElseThrow(() -> new UserNotFoundException(id));
        if(user.getRole() != Role.ADMIN){
            //samo admini mogu da vide sve profile odjednom
            throw new NonAdminProfileAccessException();
        }

        List<User> profiles = userRepository.findByRoleNot(Role.ADMIN);
        return profiles.stream()
                .map(AdminUserProfileDTO::fromUser)
                .collect(Collectors.toList());
    }

    // koristi se kako bi admin video samo jedan specifican nalog
    public AdminUserProfileDTO getProfileForAdmin(Long adminId, Long userId){
        User adminUser = userRepository.findByUserId(adminId).orElseThrow(() -> new UserNotFoundException(adminId));
        if(adminUser.getRole() != Role.ADMIN){
            //samo admini mogu da vide druge profile
            throw new NonAdminProfileAccessException();
        }

        User user = userRepository.findByUserId(userId).orElseThrow(() -> new UserNotFoundException(userId));
        if(user.getRole() == Role.ADMIN || Objects.equals(userId, adminId)){
            //admini ne mogu da gledaju svoj profil
            throw new AdminProfileAccessException();
        }

        return new AdminUserProfileDTO(
                user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getProfileImage(),
                user.getBiography(),
                user.getMotto(),
                user.isBlocked()
        );
    }

    // metoda kojom admini mogu da blokiraju korisnike
    public AdminUserProfileDTO blockProfile(Long adminId, Long userId){
        User adminUser = userRepository.findByUserId(adminId).orElseThrow(() -> new UserNotFoundException(adminId));
        if(adminUser.getRole() != Role.ADMIN){
            //samo admini mogu da blokiraju profile
            throw new NonAdminProfileBlockingException();
        }

        User userToBlock = userRepository.findByUserId(userId).orElseThrow(() -> new UserNotFoundException(userId));
        if(userToBlock.getRole() == Role.ADMIN){
            //admini ne mogu da se blokiraju medjusobno, dakle samo se blokiraju obicni korisnici
            throw new AdminBlocksOtherAdminException();
        }
        if(userToBlock.isBlocked()){
            //ako je vec blokiran baci exception
            throw new BlockedProfileBlockingException();
        }

        //menjanje samih podataka
        userToBlock.setBlocked(true);
        //cuvanje u bazi
        userRepository.save(userToBlock);

        return new AdminUserProfileDTO(
                userToBlock.getUserId(),
                userToBlock.getFirstName(),
                userToBlock.getLastName(),
                userToBlock.getProfileImage(),
                userToBlock.getBiography(),
                userToBlock.getMotto(),
                userToBlock.isBlocked()
        );
    }

    public AdminUserProfileDTO unblockProfile(Long adminId, Long userId){
        User adminUser = userRepository.findByUserId(adminId).orElseThrow(() -> new UserNotFoundException(adminId));
        if(adminUser.getRole() != Role.ADMIN){
            //samo admini mogu da blokiraju profile
            throw new NonAdminProfileUnBlockingException();
        }

        User userToBlock = userRepository.findByUserId(userId).orElseThrow(() -> new UserNotFoundException(userId));
        if(userToBlock.getRole() == Role.ADMIN){
            //admini ne mogu da se odblokiraju medjusobno, dakle samo se odblokiraju obicni korisnici
            throw new AdminBlocksOtherAdminException();
        }
        if(!userToBlock.isBlocked()){
            //ako je vec odblokiran baci exception
            throw new UnBlockedProfileUnBlockingException();
        }

        //menjanje samih podataka
        userToBlock.setBlocked(false);
        //cuvanje u bazi
        userRepository.save(userToBlock);

        return new AdminUserProfileDTO(
                userToBlock.getUserId(),
                userToBlock.getFirstName(),
                userToBlock.getLastName(),
                userToBlock.getProfileImage(),
                userToBlock.getBiography(),
                userToBlock.getMotto(),
                userToBlock.isBlocked()
        );
    }

    // metoda za pregled profila korisnika
    public UserProfileDTO getProfile(Long id){
        User user = userRepository.findByUserId(id).orElseThrow(() -> new UserNotFoundException(id));
        if(user.getRole() == Role.ADMIN){
            //admini ne mogu da gledaju svoj profil
            throw new AdminProfileAccessException();
        }
        if(user.isBlocked()){
            //korisnici ne mogu videti nalog ako je blokiran
            throw new BlockedProfileAccessException();
        }
        return new UserProfileDTO(
                user.getFirstName(),
                user.getLastName(),
                user.getProfileImage(),
                user.getBiography(),
                user.getMotto(),
                user.getUsername(),
                user.getEmail()
        );
    }

    // metoda za menjanje profila korisnika
    public UserProfileDTO modifyProfile(Long id, UserProfileDTO userProfileDTO){
        //trazeni korisnik
        User user = userRepository.findByUserId(id).orElseThrow(() -> new UserNotFoundException(id));
        //ne dozvoljavam adminu da menja profil koji nema!
        if (user.getRole() == Role.ADMIN) {
            throw new AdminProfileAccessException();
        }
        if(user.isBlocked()){
            //korisnici ne mogu menjati nalog ako je blokiran
            throw new BlockedProfileAccessException();
        }

        // menja samo polja koja su poslata (nisu null)
        if (userProfileDTO.getFirstName() != null) {
            user.setFirstName(userProfileDTO.getFirstName());
        }
        if (userProfileDTO.getLastName() != null) {
            user.setLastName(userProfileDTO.getLastName());
        }
        if (userProfileDTO.getProfileImage() != null) {
            user.setProfileImage(userProfileDTO.getProfileImage());
        }
        if (userProfileDTO.getBiography() != null) {
            user.setBiography(userProfileDTO.getBiography());
        }
        if (userProfileDTO.getMotto() != null) {
            user.setMotto(userProfileDTO.getMotto());
        }

        //cuvanje u bazi
        userRepository.save(user);
        //vracam userProfilDto kakav postji u bazi
        return new UserProfileDTO(
                user.getFirstName(),
                user.getLastName(),
                user.getProfileImage(),
                user.getBiography(),
                user.getMotto(),
                user.getUsername(),
                user.getEmail()
        );
    }

    // DODATAK: metoda koja se koristi kako bi ulogovani korisnik video sve naloge turista
    public List<InternalUserProfileDTO> getTouristsProfiles(Long id){
        User loggedUser = userRepository.findByUserId(id).orElseThrow(() -> new UserNotFoundException(id));

        List<User> profiles = userRepository.findByRole(Role.TOURIST);
        return profiles.stream()
                .map(InternalUserProfileDTO::fromUser)
                .collect(Collectors.toList());
    }

    // DODATAK: metoda koja se koristi kako bi ulogovani korisnik video samo jedan specifican nalog turiste
    public InternalUserProfileDTO getTouristsProfile(Long userId, Long touristId){
        User loggedUser = userRepository.findByUserId(userId).orElseThrow(() -> new UserNotFoundException(userId));

        User user = userRepository.findByUserId(touristId).orElseThrow(() -> new UserNotFoundException(touristId));
        if(user.getRole() != Role.TOURIST){
            //moguce je dobiti samo naloge turista
            throw new UserNotTouristException();
        }

        return new InternalUserProfileDTO(
            user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getUsername(),
                user.getEmail(),
                user.getProfileImage(),
                user.getBiography(),
                user.getMotto()
        );
    }

    public void createFromAuth(AuthSyncDTO dto) {
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setFirstName(dto.getFirstname());
        user.setLastName(dto.getLastname());
        user.setRole(Role.valueOf(dto.getRole().toUpperCase()));
        user.setBlocked(dto.getIsBlocked() != null ? dto.getIsBlocked() : false);
        userRepository.save(user);
    }

    public InternalUserProfileDTO getTouristsProfileInternal(Long touristId) {
        User user = userRepository.findByUserId(touristId)
                .orElseThrow(() -> new UserNotFoundException(touristId));
        return InternalUserProfileDTO.fromUser(user);
    }

    public String getUsernameById(Long userId){
        User user= userRepository.findByUserId(userId).orElseThrow(() -> new UserNotFoundException(userId));

        return user.getUsername();
    }

    public Long findIdByUsername(String username){
        return userRepository.findUserIdByUsername(username);
    }

    public UserProfileDTO getProfileByUsername(String username){
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username));
        if(user.getRole() == Role.ADMIN){
            //admini ne mogu da gledaju svoj profil
            throw new AdminProfileAccessException();
        }
        if(user.isBlocked()){
            //korisnici ne mogu videti nalog ako je blokiran
            throw new BlockedProfileAccessException();
        }
        return new UserProfileDTO(
                user.getFirstName(),
                user.getLastName(),
                user.getProfileImage(),
                user.getBiography(),
                user.getMotto(),
                user.getUsername(),
                user.getEmail()
        );
    }
}

package com.example.stakeholders_service.Grpc;

import com.example.stakeholders_service.Dto.UserProfileDTO;
import com.example.stakeholders_service.Service.UserService;
import com.example.stakeholders_service.grpc.*;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Omogućava ostalim servisima (Tour Service) da pristupe
 * informacijama o korisnicima preko gRPC-a umesto HTTP-a
 */
@GrpcService
public class StakeholdersGrpcService extends StakeholdersGrpcGrpc.StakeholdersGrpcImplBase {

    @Autowired
    private UserService userService;

    /**
     * Metoda 1: Preuzmi profil korisnika po ID-u
     * Tour Service ovo koristi da sazna ko je autor ture
     */
    @Override
    public void getUserProfile(
            GetUserProfileRequest request,
            StreamObserver<UserProfileResponse> responseObserver
    ) {
        try {
            long userId = request.getUserId();

            // Validacija
            if (userId <= 0) {
                UserProfileResponse errorResponse = UserProfileResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("Neispravan user ID")
                        .build();
                responseObserver.onNext(errorResponse);
                responseObserver.onCompleted();
                return;
            }

            // Pozovi service da dobije profil
            UserProfileDTO profile = userService.getProfile(userId);

            if (profile == null) {
                UserProfileResponse errorResponse = UserProfileResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("Korisnik sa ID " + userId + " ne postoji")
                        .build();
                responseObserver.onNext(errorResponse);
                responseObserver.onCompleted();
                return;
            }

            // Konvertujem DTO u gRPC response
            UserProfileResponse response = UserProfileResponse.newBuilder()
                    .setUserId(userId)
                    .setFirstName(profile.getFirstName() != null ? profile.getFirstName() : "")
                    .setLastName(profile.getLastName() != null ? profile.getLastName() : "")
                    .setProfileImage(profile.getProfileImage() != null ? profile.getProfileImage() : "")
                    .setBiography(profile.getBiography() != null ? profile.getBiography() : "")
                    .setMotto(profile.getMotto() != null ? profile.getMotto() : "")
                    .setUsername(profile.getUsername() != null ? profile.getUsername() : "")
                    .setEmail(profile.getEmail() != null ? profile.getEmail() : "")
                    .setSuccess(true)
                    .setMessage("Profil uspešno preuzet")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            System.out.println("[gRPC] GetUserProfile(" + userId + ") → OK");

        } catch (Exception e) {
            System.err.println("[gRPC] GetUserProfile ERROR: " + e.getMessage());

            UserProfileResponse errorResponse = UserProfileResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Greška: " + e.getMessage())
                    .build();
            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();
        }
    }


    /**
     * Metoda 2: Preuzmi profil po username-u
     * Tour Service ovo koristi da pronađe korisnika po username-u
     */
    @Override
    public void getUserProfileByUsername(
            GetUserProfileByUsernameRequest request,
            StreamObserver<UserProfileResponse> responseObserver
    ) {
        try {
            String username = request.getUsername();

            // Validacija
            if (username == null || username.trim().isEmpty()) {
                UserProfileResponse errorResponse = UserProfileResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("Username je obavezan")
                        .build();
                responseObserver.onNext(errorResponse);
                responseObserver.onCompleted();
                return;
            }

            UserProfileDTO profile = userService.getProfileByUsername(username);

            if (profile == null) {
                UserProfileResponse errorResponse = UserProfileResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("Korisnik sa korisnickim imenom " + username + " ne postoji")
                        .build();
                responseObserver.onNext(errorResponse);
                responseObserver.onCompleted();
                return;
            }

            // Samo nacin da nekako dobavim userId
            Long userId = userService.findIdByUsername(username);

            // Konvertujem DTO u gRPC response
            UserProfileResponse response = UserProfileResponse.newBuilder()
                    .setUserId(userId)
                    .setFirstName(profile.getFirstName() != null ? profile.getFirstName() : "")
                    .setLastName(profile.getLastName() != null ? profile.getLastName() : "")
                    .setProfileImage(profile.getProfileImage() != null ? profile.getProfileImage() : "")
                    .setBiography(profile.getBiography() != null ? profile.getBiography() : "")
                    .setMotto(profile.getMotto() != null ? profile.getMotto() : "")
                    .setUsername(profile.getUsername() != null ? profile.getUsername() : "")
                    .setEmail(profile.getEmail() != null ? profile.getEmail() : "")
                    .setSuccess(true)
                    .setMessage("Profil uspešno preuzet")
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

            System.out.println("[gRPC] GetUserProfileByUsername(" + username + ") → OK");


        } catch (Exception e) {
            System.err.println("[gRPC] GetUserProfileByUsername ERROR: " + e.getMessage());

            UserProfileResponse errorResponse = UserProfileResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Greška: " + e.getMessage())
                    .build();
            responseObserver.onNext(errorResponse);
            responseObserver.onCompleted();
        }
    }
}
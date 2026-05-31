package com.example.tour_service.Grpc;
import com.example.stakeholders_service.grpc.GetUserProfileByUsernameRequest;
import com.example.stakeholders_service.grpc.GetUserProfileRequest;
import com.example.stakeholders_service.grpc.StakeholdersGrpcGrpc;
import com.example.stakeholders_service.grpc.UserProfileResponse;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.stereotype.Component;

/**
 * StakeholdersGrpcClient - gRPC klijent za komunikaciju sa Stakeholders servisom
 * Tour Service koristi ovaj klijent da pronađe info o korisnicima
 * Umesto HTTP zahtjeva, koristi gRPC (brže, binarno)
 */
@Component
public class StakeholdersGrpcClient {

    private final StakeholdersGrpcGrpc.StakeholdersGrpcBlockingStub stub;
    private final ManagedChannel channel;

    /**
     * Konstruktor - Kreira konekciju na Stakeholders servis
     *
     * U Docker: "stakeholders-service:50052"
     * Na localhost: "localhost:50052"
     */
    public StakeholdersGrpcClient() {
        String target = "stakeholders-service:50052";    // Docker
        // String target = "localhost:50052";            // Lokalno

        this.channel = ManagedChannelBuilder
                .forTarget(target)
                .usePlaintext()                          // Bez SSL/TLS
                .build();

        // Kreiraj stub (klijent)
        this.stub = StakeholdersGrpcGrpc.newBlockingStub(channel);

        System.out.println("[Tour Service] Stakeholders gRPC klijent inicijalizovan → " + target);
    }

    /**
     * Preuzmi profil korisnika po ID-u
     *
     * @param userId ID korisnika
     * @return Profil korisnika sa svim podacima
     */
    public UserProfileResponse getUserProfile(long userId) {
        try {
            // Kreiraj zahtev
            GetUserProfileRequest request = GetUserProfileRequest.newBuilder()
                    .setUserId(userId)
                    .build();

            // Pozovi gRPC metodu
            UserProfileResponse response = stub.getUserProfile(request);

            if (!response.getSuccess()) {
                System.err.println("[gRPC] getUserProfile(" + userId + "): " + response.getMessage());
                return null;
            }

            System.out.println("[gRPC] getUserProfile(" + userId + ") → " + response.getFirstName() + " " + response.getLastName());
            return response;

        } catch (Exception e) {
            System.err.println("[gRPC] getUserProfile ERROR: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Preuzmi profil po username-u
     *
     * @param username Username korisnika
     * @return Profil korisnika
     */
    public UserProfileResponse getUserProfileByUsername(String username) {
        try {
            // Kreiraj zahtev
            GetUserProfileByUsernameRequest request = GetUserProfileByUsernameRequest.newBuilder()
                    .setUsername(username)
                    .build();

            // Pozovi gRPC metodu
            UserProfileResponse response = stub.getUserProfileByUsername(request);

            if (!response.getSuccess()) {
                System.err.println("[gRPC] getUserProfileByUsername(" + username + "): " + response.getMessage());
                return null;
            }

            System.out.println("[gRPC] getUserProfileByUsername(" + username + ") → OK");
            return response;

        } catch (Exception e) {
            System.err.println("[gRPC] getUserProfileByUsername ERROR: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Zatvori konekciju
     * Pozova se pre nego što se aplikacija ugasi
     */
    public void shutdown() {
        if (channel != null && !channel.isShutdown()) {
            channel.shutdown();
            System.out.println("Stakeholders gRPC kanal zatvoren");
        }
    }
}

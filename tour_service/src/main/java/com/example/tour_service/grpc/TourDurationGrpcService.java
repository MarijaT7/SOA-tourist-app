package com.example.tour_service.grpc;

import com.example.tour_service.Dto.TourDurationDto;
import com.example.tour_service.Enum.TransportType;
import com.example.tour_service.Service.TourDurationService;
import com.example.tour_service.Utils.JwtUtil;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class TourDurationGrpcService extends com.example.tour_service.grpc.TourDurationGrpcGrpc.TourDurationGrpcImplBase {

    private final TourDurationService tourDurationService;
    private final JwtUtil jwtUtil;

    public TourDurationGrpcService(TourDurationService tourDurationService,
                                   JwtUtil jwtUtil) {
        this.tourDurationService = tourDurationService;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void addTourDuration(com.example.tour_service.grpc.AddTourDurationRequest request,
                                StreamObserver<com.example.tour_service.grpc.AddTourDurationResponse> responseObserver) {
        try {
            String token = request.getJwtToken();
            Long userId  = jwtUtil.extractUserId(token);   // Bug 2 fix — userId je potreban
            String role  = jwtUtil.extractRole(token);

            if (!"guide".equalsIgnoreCase(role)) {
                responseObserver.onNext(com.example.tour_service.grpc.AddTourDurationResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("Samo vodiči mogu dodavati vreme izvršavanja!")
                        .build());
                responseObserver.onCompleted();
                return;
            }

            TourDurationDto dto = new TourDurationDto(
                    request.getTourId(),
                    TransportType.valueOf(request.getTransportType()),
                    request.getDurationMinutes()
            );

            TourDurationDto saved = tourDurationService.addDuration(userId, dto);

            responseObserver.onNext(com.example.tour_service.grpc.AddTourDurationResponse.newBuilder()
                    .setTourId(saved.getTourId())
                    .setTransportType(saved.getTransportType().name())
                    .setDurationMinutes(saved.getDurationMinutes())
                    .setSuccess(true)
                    .setMessage("OK")
                    .build());

        } catch (Exception e) {
            // Hvata i RuntimeException iz servisa (nemate dozvolu, tura ne postoji...)
            responseObserver.onNext(com.example.tour_service.grpc.AddTourDurationResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage(e.getMessage())
                    .build());
        }
        responseObserver.onCompleted();
    }
}
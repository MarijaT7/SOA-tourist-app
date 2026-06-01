package com.example.tour_service.grpc;

import com.example.tour_service.Dto.CreateKeyPointDto;
import com.example.tour_service.Model.KeyPoint;
import com.example.tour_service.Repository.TourRepository;
import com.example.tour_service.Service.KeyPointService;
import com.example.tour_service.Utils.JwtUtil;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService  // <-- ovo je dovoljno, Spring Boot auto-registruje servis
public class KeyPointGrpcService extends com.example.tour_service.grpc.KeyPointGrpcGrpc.KeyPointGrpcImplBase {

    private final KeyPointService keyPointService;
    private final TourRepository tourRepository;
    private final JwtUtil jwtUtil;

    public KeyPointGrpcService(KeyPointService keyPointService,
                               TourRepository tourRepository,
                               JwtUtil jwtUtil) {
        this.keyPointService = keyPointService;
        this.tourRepository = tourRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void createKeyPoint(com.example.tour_service.grpc.CreateKeyPointRequest request,
                               StreamObserver<com.example.tour_service.grpc.CreateKeyPointResponse> responseObserver) {
        try {
            // Ista logika kao u HTTP kontroleru — validacija JWT-a
            String token = request.getJwtToken();
            Long userId = jwtUtil.extractUserId(token);
            String role = jwtUtil.extractRole(token);

            if (!"guide".equalsIgnoreCase(role)) {
                responseObserver.onNext(com.example.tour_service.grpc.CreateKeyPointResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("Samo vodiči mogu dodavati ključne tačke!")
                        .build());
                responseObserver.onCompleted();
                return;
            }

            var tourOpt = tourRepository.findById(request.getTourId());
            if (tourOpt.isEmpty()) {
                responseObserver.onNext(com.example.tour_service.grpc.CreateKeyPointResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("Tura ne postoji!")
                        .build());
                responseObserver.onCompleted();
                return;
            }

            if (!tourOpt.get().getAuthorId().equals(userId)) {
                responseObserver.onNext(com.example.tour_service.grpc.CreateKeyPointResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("Samo autor može dodavati ključne tačke!")
                        .build());
                responseObserver.onCompleted();
                return;
            }

            // Mapiraj request → DTO → servis
            CreateKeyPointDto dto = new CreateKeyPointDto();
            dto.setTourId(request.getTourId());
            dto.setName(request.getName());
            dto.setDescription(request.getDescription());
            dto.setImageUrl(request.getImageUrl());
            dto.setLatitude(request.getLatitude());
            dto.setLongitude(request.getLongitude());

            KeyPoint saved = keyPointService.createKeyPoint(userId, dto);

            // Vrati response
            responseObserver.onNext(com.example.tour_service.grpc.CreateKeyPointResponse.newBuilder()
                    .setId(saved.getId())
                    .setTourId(saved.getTourId())
                    .setName(saved.getName())
                    .setDescription(saved.getDescription())
                    .setImageUrl(saved.getImageUrl())
                    .setLatitude(saved.getLatitude())
                    .setLongitude(saved.getLongitude())
                    .setSuccess(true)
                    .setMessage("OK")
                    .build());

        } catch (Exception e) {
            responseObserver.onNext(com.example.tour_service.grpc.CreateKeyPointResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage(e.getMessage())
                    .build());
        }
        responseObserver.onCompleted();
    }
}
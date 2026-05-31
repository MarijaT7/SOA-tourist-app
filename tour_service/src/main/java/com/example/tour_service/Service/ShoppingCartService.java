package com.example.tour_service.Service;

import com.example.tour_service.Dto.*;
import com.example.tour_service.Enum.Status;
import com.example.tour_service.Exception.*;
import com.example.tour_service.Model.OrderItem;
import com.example.tour_service.Model.ShoppingCart;
import com.example.tour_service.Model.Tour;
import com.example.tour_service.Model.TourPurchaseToken;
import com.example.tour_service.Repository.ShoppingCartRepository;
import com.example.tour_service.Repository.TourPurchaseTokenRepository;
import com.example.tour_service.Repository.TourRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ShoppingCartService {
    private final ShoppingCartRepository shoppingCartRepository;
    private final TourPurchaseTokenRepository tokenRepository;
    private final TourRepository tourRepository;

    private static final java.lang.String JWT_SECRET = "your-secure-secret-key-which-is-so-lovely-this-secret-key-was-to-short-i-hope-now-its-not";
    private static final long TOKEN_EXPIRATION_DAYS = 365;

    public ShoppingCartService(ShoppingCartRepository shoppingCartRepository,
                               TourPurchaseTokenRepository tokenRepository,
                               TourRepository tourRepository) {
        this.shoppingCartRepository = shoppingCartRepository;
        this.tokenRepository = tokenRepository;
        this.tourRepository = tourRepository;
    }

    // Preuzimanje korpe datog turiste ili kreiranje korpe ako je nema u bazi
    public ShoppingCart getOrCreateCart(Long touristId){
        return shoppingCartRepository.findByTouristId(touristId)
                .orElseGet(() -> {
                    ShoppingCart newCart = new ShoppingCart(touristId);
                    return shoppingCartRepository.save(newCart);
                });
    }

    // Dodavanje ture u korpu
    @Transactional
    public ShoppingCartDto addToCart(Long touristId, AddToCartDto dto) {
        // Validacija
        Optional<Tour> tour = tourRepository.findById(dto.getTourId());
        if (tour.isEmpty()) {
            throw new TourNotFoundException(dto.getTourId());
        }

        Tour t = tour.get();

        // Provera da li je tura objavljena
        if (!t.getStatus().equals(Status.PUBLISHED)) {
            throw new TourNotPublished();
        }

        // Provera da li je već u korpi
        ShoppingCart cart = getOrCreateCart(touristId);
        boolean alreadyInCart = cart.getItems().stream()
                .anyMatch(item -> item.getTourId().equals(dto.getTourId()));

        if (alreadyInCart) {
            throw new TourAlreadyInCart();
        }

        // Ako nije u korpi , dodaj stavku
        OrderItem item = new OrderItem(dto.getTourId(), t.getTitle(), t.getPrice());
        cart.addItem(item);

        shoppingCartRepository.save(cart);

        List<OrderItemDto> itemDtos = transformToOrderDtos(cart.getItems());

        ShoppingCartDto shoppingCartDto = new ShoppingCartDto(cart.getId(), cart.getTouristId(), itemDtos, cart.getTotalPrice());
        return shoppingCartDto;
    }

    // Ukloni turu iz korpe
    @Transactional
    public ShoppingCartDto removeFromCart(Long touristId, Long itemId) {
        ShoppingCart cart = getOrCreateCart(touristId);
        cart.removeItem(itemId);
        shoppingCartRepository.save(cart);
        return transformToShoppingDto(cart);
    }

    // Preuzmi korpu turiste
    public ShoppingCartDto getCart(Long touristId) {
        ShoppingCart shoppingCart = getOrCreateCart(touristId);
        return transformToShoppingDto(shoppingCart);
    }

    // Isprazni korpu
    @Transactional
    public void clearCart(Long touristId) {
        ShoppingCart cart = getOrCreateCart(touristId);
        cart.clearCart();
        shoppingCartRepository.save(cart);
    }

    // Radi checkout -> kreiraju se tokeni ya sve Order items u korpi
    @Transactional
    public CheckOutResponseDto checkout(Long touristId) {
        ShoppingCart cart = getOrCreateCart(touristId);

        if (cart.getItems().isEmpty()) {
            throw new CartIsEmptyException();
        }

        List<TourPurchaseToken> tokens = new ArrayList<>();
        Double totalPrice = 0.0;

        // Za svaku stavku u korpi kreiram token
        for (OrderItem item : cart.getItems()) {

            // Uveravam se da tura koja predstavlja order item i dalje postoji
            Optional<Tour> tour = tourRepository.findById(item.getTourId());
            if (tour.isEmpty() || !tour.get().getStatus().equals(Status.PUBLISHED)) {
                throw new TourNotAvailbleException();
            }

            // Generisem token
            String jwtToken = generatePurchaseToken(touristId, item.getTourId(), item.getTourName());

            // CUvam token
            TourPurchaseToken purchaseToken = new TourPurchaseToken(
                    touristId,
                    item.getTourId(),
                    item.getTourName(),
                    item.getPrice(),
                    jwtToken
            );
            tokens.add(tokenRepository.save(purchaseToken));
            totalPrice += item.getPrice();
        }

        // Posto je odradjen checkout -> praznimm korpu
        cart.clearCart();
        shoppingCartRepository.save(cart);

        List<TourPurchaseTokenDto> tokenDtos = tokens.stream()
                .map(this::convertToTokenDto)
                .collect(Collectors.toList());

        CheckOutResponseDto response = new CheckOutResponseDto();
        response.setTokens(tokenDtos);
        response.setTotalPrice(totalPrice);
        response.setSuccess(true);
        response.setMessage("Kupovina je uspešna! Dobili ste " + tokens.size() + " tokena(a)");

        return response;
    }


    // Samo pomocne funkcije

    private String generatePurchaseToken(Long touristId, Long tourId, String tourName) {
        Key key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes());

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + (TOKEN_EXPIRATION_DAYS * 24 * 60 * 60 * 1000));

        return Jwts.builder()
                .setSubject(String.valueOf(touristId))
                .claim("tourist_id", touristId)
                .claim("tour_id", tourId)
                .claim("tour_name", tourName)
                .claim("type", "purchase_token")
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }

    public boolean validatePurchaseToken(String token) {
        try {
            Key key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes());
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    private TourPurchaseTokenDto convertToTokenDto(TourPurchaseToken token) {
        TourPurchaseTokenDto dto = new TourPurchaseTokenDto();
        dto.setId(token.getId());
        dto.setTourId(token.getTourId());
        dto.setTourName(token.getTourName());
        dto.setPrice(token.getPrice());
        dto.setToken(token.getToken());
        dto.setPurchasedAt(token.getPurchasedAt().toString());
        return dto;
    }


    // Trazi tokene za turistu
    public List<TourPurchaseToken> getUserTokens(Long touristId) {
        return tokenRepository.findByTouristId(touristId);
    }

    // Trazi token za turu
    public boolean hasPurchasedTour(Long touristId, Long tourId) {
        return tokenRepository.existsByTouristIdAndTourId(touristId, tourId);
    }

    // Oznaci token kao koriscen
    @Transactional
    public void markTokenAsUsed(String token) {
        Optional<TourPurchaseToken> purchaseToken = tokenRepository.findByToken(token);
        if (purchaseToken.isPresent()) {
            TourPurchaseToken t = purchaseToken.get();
            t.setUsed(true);
            t.setUsedAt(LocalDateTime.now());
            tokenRepository.save(t);
        }
    }

    //pomocna metoda za pretvaranje orderItem u orderItemDto
    private List<OrderItemDto> transformToOrderDtos(List<OrderItem> orderItems){
        List<OrderItemDto> dtos = new ArrayList<>();
        for( OrderItem item : orderItems){
            OrderItemDto orderItemDto = new OrderItemDto(item.getId(), item.getTourId(), item.getTourName(), item.getPrice());
            dtos.add(orderItemDto);
        }
        return dtos;
    }

    //pomocna metoda za pretvaranje ShoppingCart u shoppingCartDto
    private ShoppingCartDto transformToShoppingDto(ShoppingCart shoppingCart){
        ShoppingCartDto shoppingCartDto = new ShoppingCartDto(shoppingCart.getId(), shoppingCart.getTouristId(), transformToOrderDtos(shoppingCart.getItems()), shoppingCart.getTotalPrice());
        return shoppingCartDto;
    }

}

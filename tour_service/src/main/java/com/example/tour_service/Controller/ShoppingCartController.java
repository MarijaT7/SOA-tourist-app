package com.example.tour_service.Controller;

import com.example.tour_service.Dto.AddToCartDto;
import com.example.tour_service.Dto.CheckOutResponseDto;
import com.example.tour_service.Dto.ShoppingCartDto;
import com.example.tour_service.Model.ShoppingCart;
import com.example.tour_service.Service.ShoppingCartService;
import com.example.tour_service.Utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/shopping-cart")
public class ShoppingCartController {
    private final ShoppingCartService shoppingCartService;
    private final JwtUtil jwtUtil;

    public ShoppingCartController(ShoppingCartService shoppingCartService, JwtUtil jwtUtil) {
        this.shoppingCartService = shoppingCartService;
        this.jwtUtil = jwtUtil;
    }

    // Preuzmi korpu ulogovanog turiste
    @GetMapping("/my-cart")
    public ResponseEntity<?> getMyCart(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti mogu da upravljaju korpom.");
        }
        ShoppingCartDto cartDto = shoppingCartService.getCart(userId);
        return ResponseEntity.ok(cartDto);
    }

    //Dodaj turu u korpu
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestHeader("Authorization") String authHeader,
                                       @RequestBody AddToCartDto dto) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti mogu da dodaju ture u korpu.");
        }
        ShoppingCartDto updatedCartDto = shoppingCartService.addToCart(userId, dto);
        return ResponseEntity.ok(updatedCartDto);
    }

    // Ukloni stavku iz korpe
    @DeleteMapping("/item/{itemId}")
    public ResponseEntity<?> removeFromCart(@RequestHeader("Authorization") String authHeader,
                                            @PathVariable Long itemId) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti mogu da brisu ture iz korpu.");
        }
        ShoppingCartDto updatedCartDto = shoppingCartService.removeFromCart(userId, itemId);
        return ResponseEntity.ok(updatedCartDto);
    }

    // Isprazni celu korpu
    @PostMapping("/clear")
    public ResponseEntity<?> clearCart(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti mogu da isprazne celu korpu.");
        }
        shoppingCartService.clearCart(userId);
        return ResponseEntity.ok("Korpa je ispraznjena.");
    }

    // Izvrši kupovinu -> kreiraj purchase tokene za sve stavke
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti mogu da vrse kupovinu.");
        }
        CheckOutResponseDto response = shoppingCartService.checkout(userId);
        return ResponseEntity.ok(response);
    }

    // Preuzmi sve moje kupljene ture (msm na tokene)
    @GetMapping("/my-purchases")
    public ResponseEntity<?> getMyPurchases(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        Long userId = jwtUtil.extractUserId(token);
        String role = jwtUtil.extractRole(token);
        if (!"tourist".equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).body("Samo turisti mogu da preuzmu kupljene ture.");
        }
        var tokens = shoppingCartService.getUserTokens(userId);
        return ResponseEntity.ok(tokens);
    }

    // Odredi da li je token validan
    @GetMapping("/validate/{token}")
    public ResponseEntity<?> validateToken(@PathVariable String token) {
        boolean isValid = shoppingCartService.validatePurchaseToken(token);
        return ResponseEntity.ok(new ValidateTokenResponse(isValid));
    }

    // Pomocna klasa, cudno mi je da je drzim ovde, ali hajdee
    static class ValidateTokenResponse {
        private boolean valid;

        public ValidateTokenResponse(boolean valid) {
            this.valid = valid;
        }

        public boolean isValid() {
            return valid;
        }

        public void setValid(boolean valid) {
            this.valid = valid;
        }
    }
}

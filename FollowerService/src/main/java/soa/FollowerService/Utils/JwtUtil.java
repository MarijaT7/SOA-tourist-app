package soa.FollowerService.Utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.Key;

@Component
public class JwtUtil {

    private final SecretKey key;

    public JwtUtil(@Value("${jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Long getUserId(String token) {
        Object id = parseToken(token).get("user_id");
        if (id instanceof Number) {
            return ((Number) id).longValue(); // Ovo bezbedno pretvara i Integer i Long u Long
        }
        return null;
    }

    public String getUsername(String token) {
        return parseToken(token).get("username", String.class);
    }
}

package com.dms.deverytime.global.security.jwt;

import com.dms.deverytime.global.exception.DeveryTimeException;
import com.dms.deverytime.global.exception.ErrorCode;
import com.dms.deverytime.global.security.auth.CustomUserDetailsService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtProvider {

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtProperties jwtProperties;
    private final SecretKey secretKey;
    private static final String ACCESS_TOKEN = "access";
    private static final String REFRESH_TOKEN = "refresh";

    public JwtProvider(JwtProperties jwtProperties, CustomUserDetailsService customUserDetailsService){
        this.customUserDetailsService = customUserDetailsService;
        this.jwtProperties = jwtProperties;
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(Long userId){
        return generateToken(userId, ACCESS_TOKEN, jwtProperties.accessTokenExpiration());
    }

    public String generateRefreshToken(Long userId){
        return generateToken(userId, REFRESH_TOKEN, jwtProperties.refreshTokenExpiration());
    }

    private String generateToken(Long userId, String type, Long time){
        Date now = new Date();

        return Jwts.builder()
                .subject(userId.toString())
                .id(UUID.randomUUID().toString())
                .issuedAt(now)
                .expiration(new Date(now.getTime() + time))
                .claim("type", type)
                .signWith(secretKey)
                .compact();
    }

    public Claims getClaims(String token){
        try{
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e){
            throw new DeveryTimeException(ErrorCode.TOKEN_EXPIRED);
        } catch (JwtException | IllegalArgumentException e) {
            throw new DeveryTimeException(ErrorCode.TOKEN_INVALID);
        }
    }

    public Long getUserId(String token){
        return Long.valueOf(getClaims(token).getSubject());
    }

    public Authentication getAuthentication(String token){

        validateAccessToken(token);

        Long userId = getUserId(token);
        UserDetails userDetails =
                customUserDetailsService.loadUserByUsername(userId.toString());

        return new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );
    }

    public LocalDateTime getExpiration(String token){
        Date expiration = getClaims(token).getExpiration();

        return expiration.toInstant()
                .atZone(ZoneId.of("Asia/Seoul")).toLocalDateTime();
    }

    public Duration getRemainingTime(String token){
        Date expiration = getClaims(token).getExpiration();

        return Duration.between(Instant.now(), expiration.toInstant());
    }

    public void validateAccessToken(String token){
        String type = getClaims(token).get("type", String.class);

        if (!ACCESS_TOKEN.equals(type))
            throw new DeveryTimeException(ErrorCode.TOKEN_INVALID);
    }

    public void validateRefreshToken(String token){
        String type = getClaims(token).get("type", String.class);

        if (!REFRESH_TOKEN.equals(type))
            throw new DeveryTimeException(ErrorCode.TOKEN_INVALID);
    }
}

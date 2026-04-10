package mx.com.ficachi.fch_luca_back.master.login.auth;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.io.Decoders;
import javax.crypto.SecretKey;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

/**
 * Clase que define  los tiempos de los tokens TEMPORAL y MAIN, y se encarga de crear los tokens para LUCA.
 */
@Component
public class TokenJwtConfig {

    /**
     * Encriptación que se usara para los tokens.
     */
    //private static final Key SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    private static SecretKey getSigningKey() {
        String secret = "JWTSECRETFCHLUCA19032026SEGURAKEY32";
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Tiempo de vida que tendrán los tokens temporal en segundos.
     */
    public static final long TEMPORAL_TOKEN_EXPIRATION = 1800;
    /**
     * Tiempo de vida que tendrán los tokens main en segundos.
     */
    public static final long MAIN_TOKEN_EXPIRATION = 300;
    /**
     * Tiempo de vida que tendrán los tokens recuperacion en segundos.
     */
    public static final long RECUPERACION_TOKEN_EXPIRATION = 300;
   /* Tiempo de vida que tendrán la lista de las sesiones en segundos.
            */
    public static final long SESSION_LIST_EXPIRATION = 4500;

    public static final String PREFIX_TOKEN = "Bearer ";
    public static final String HEADER_AUTHORIZATION = "Authorization";

    public static final long PERMISOS_EXPIRATION = 1815;
    public static final long ZONA_HORARIA_EXPIRATION = 1815;
    /**
     * Generar un token denominado temporal el cual caduca cada 75 segundos.
     * @param email Correo de usuario.
     */
    public static String generateTemporalToken(String email, String ip) {
        return Jwts.builder()
                .setSubject(email)
                .claim("ip", ip)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ((TEMPORAL_TOKEN_EXPIRATION + 15) * 1000)))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Generar un token denominado main el cual caduca cada hora con 1 minuto.
     * @param email Correo de usuario.
     */
    public static String generateMainToken(String email) {

        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ((TEMPORAL_TOKEN_EXPIRATION + 60) * 1000)))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Generar un token denominado recuperacion el cual caduca cada 5 minutos.
     * @param email Correo de usuario.
     */
    public static String generateRecpToken(String email) {
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + (RECUPERACION_TOKEN_EXPIRATION * 1000)))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Desencriptar el token.
     */
    public static Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public static String getPrivateIpClaim(Claims claims) {
        if (claims == null) return null;
        return claims.get("ip", String.class);
    }

    public static boolean isTokenValid(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException e) {
            return false; // El token ha expirado
        }
    }

    public static String getUsernameFromToken(String token) {
        if (token == null || token.isBlank()) return null;
        if (token.startsWith(PREFIX_TOKEN)) token = token.substring(PREFIX_TOKEN.length()).trim();
        try {
            return parseToken(token).getSubject();
        } catch (JwtException e) {
            return null;
        }
    }


}
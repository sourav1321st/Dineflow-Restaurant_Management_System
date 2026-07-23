package com.dineflow_backend.restaurantmanagementsystem_bcknd.security;

import com.dineflow_backend.restaurantmanagementsystem_bcknd.entity.Restaurant;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    @Value("${jwt.secret}")         //"@Value" It tells spring Read this value from application.properties and assign it to this variable.
    private String secretKey;

    @Value("${jwt.expiration}")
    private long jwtExpiration;

    private SecretKey getSignInKey() {
        return Keys.hmacShaKeyFor(                      //"Keys.hmacShaKeyFor(...)"This converts those bytes into a proper SecretKey
                                                            // object that the JWT library understands.
                secretKey.getBytes(StandardCharsets.UTF_8)      //"getBytes(StandardCharsets.UTF_8)" Computers don't sign text.
                                                                // They sign bytes.
        );
    }

    public String generateToken(Restaurant restaurant) {

        return Jwts.builder()
                .subject(restaurant.getEmail())       //The subject identifies the owner of the token.
                .issuedAt(new Date(System.currentTimeMillis()))     //Stores the creation time.
                .expiration(new Date(System.currentTimeMillis() + jwtExpiration))    //Sets when the token becomes invalid.
                .signWith(getSignInKey())       //This is where the signature is created.
                .compact();     //Finally converts everything into a JWT string.
                                // example- eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJmb29kQGdtYWlsLmNvbSJ9.H9Dksm...
    }

    private Claims extractAllClaims(String token) {

        return Jwts.parser()                    //".parser"is there to read the jwt tokens.
                .verifyWith(getSignInKey())     //Verify if the Token is matching to the original one or not.
                .build()                        //It is there to convert these thing to an object
                .parseSignedClaims(token)       //It separates it into: Header.Payload.Signature (XXXXX.YYYYY.ZZZZ)
                .getPayload();                  //return the Claims & Claims contain everything inside the Payload.
    }

    public String extractUsername(String token){  // This method is there to Identify the owner of the JWT token
        return extractAllClaims(token)
                .getSubject();
    }

    //Method extracting exp date & Check Expiration of the current token
    private Date extractExpiration(String token) {

        return extractAllClaims(token)
                .getExpiration();
    }
    private boolean isTokenExpired(String token) {

        return extractExpiration(token)
                .before(new Date());
    }
    //-------------------


    public boolean validateToken(String token, UserDetails userDetails) {

        String username = extractUsername(token);

        return username.equals(userDetails.getUsername())
                && !isTokenExpired(token);
    }
}

/*
generateToken() → Create a JWT.
extractAllClaims() → Parse the token once.
extractUsername() → Read the email.
extractExpiration() → Read expiry time.
isTokenExpired() → Check if expired.
validateToken() → Combine identity and expiry checks.
*/
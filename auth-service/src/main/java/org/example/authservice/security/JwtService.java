package org.example.authservice.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSSigner;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.example.authservice.models.User;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class JwtService {
    private static final long ACCESS_TOKEN_TTL_SECONDS=900;
    private final RSAKey rsaKey;
    private final JWSSigner signer;
    public JwtService()throws Exception{
        this.rsaKey=new RSAKeyGenerator(2048)
                .keyID(UUID.randomUUID().toString())
                .algorithm(JWSAlgorithm.RS256)
                .keyUse(KeyUse.SIGNATURE)
                .generate();
        this.signer=new RSASSASigner(rsaKey);
    }
    public String generateAccessToken(User user, Collection<String> roles){
        Instant now= Instant.now();
        JWTClaimsSet claims=new JWTClaimsSet.Builder()
                .subject(user.getId().toString())
                .claim("roles",roles)
                .jwtID(UUID.randomUUID().toString())
                .issuer("settleFlow")
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(ACCESS_TOKEN_TTL_SECONDS)))
                .build();
        JWSHeader header=new JWSHeader.Builder(JWSAlgorithm.RS256)
                .keyID(rsaKey.getKeyID())
                .build();
        SignedJWT signedJWT=new SignedJWT(header,claims);
        try{
            signedJWT.sign(signer);
            return signedJWT.serialize();
        }
        catch (JOSEException e){
            throw new IllegalArgumentException("Failed to sign JWT",e);
        }
    }
    public Map<String,Object> publicJwtSet(){
        return new JWKSet(rsaKey.toPublicJWK()).toJSONObject();
    }
    public long getAccessTokenTtlSeconds(){
        return ACCESS_TOKEN_TTL_SECONDS;
    }

}

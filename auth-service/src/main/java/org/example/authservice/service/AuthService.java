package org.example.authservice.service;

import org.springframework.transaction.annotation.Transactional;
import org.example.authservice.Exception.AuthenticationException;
import org.example.authservice.Exception.TokenReuseException;
import org.example.authservice.dto.RegistrationRequest;
import org.example.authservice.helper.AuthHelper;
import org.example.authservice.helper.TokenUtils;
import org.example.authservice.models.AuthResponse;
import org.example.authservice.models.RefreshToken;
import org.example.authservice.models.User;
import org.example.authservice.models.UserStatus;
import org.example.authservice.repository.RefreshTokenRepository;
import org.example.authservice.repository.UserRepository;
import org.example.authservice.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthHelper authHelper;
    private final JwtService jwtService;
    private final RefreshTokenRepository refreshTokenRepository;
    public AuthService(UserRepository userRepository,PasswordEncoder passwordEncoder,AuthHelper authHelper,JwtService jwtService,RefreshTokenRepository refreshTokenRepository){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
        this.authHelper=authHelper;
        this.jwtService=jwtService;
        this.refreshTokenRepository=refreshTokenRepository;
    }
    @Transactional
    public void CreateUser(RegistrationRequest request){
        String email= request.email().trim().toLowerCase(Locale.ROOT);
        Optional<User> existingUser=userRepository.getUserByEmail(email);
        if(existingUser.isPresent()){
            throw new AuthenticationException("User Already Exists");
        }
        String hash=passwordEncoder.encode(request.password());
        User user=new User(email, hash, UserStatus.ACTIVE, Timestamp.from(Instant.now()));
        user.addRole("ROLE_USER");
        try {
            userRepository.saveAndFlush(user);
        }
        catch (DataIntegrityViolationException e){
            if(authHelper.isEmailViolation(e)){
                throw new AuthenticationException("User Already Exists");
            }
            throw e;
        }
    }

    @Transactional
    public AuthResponse login(RegistrationRequest request){
        String email= request.email().trim().toLowerCase(Locale.ROOT);
        User user=userRepository.getUserByEmail(email)
                .orElseThrow(()->new AuthenticationException("Invalid email or password"));
        if(user.getStatus()!=UserStatus.ACTIVE){
            throw new AuthenticationException("Invalid email or password");
        }
        if(!passwordEncoder.matches(request.password(), user.getPassword_hash())){
            throw new AuthenticationException("Invalid email or password");
        }
        String accessToken=jwtService.generateAccessToken(user,user.getRoles());
        String rawRefreshToken= TokenUtils.generateOpaqueToken();
        String tokenHash=TokenUtils.sha256Hex(rawRefreshToken);
        RefreshToken entity=new RefreshToken(
                user.getId(),
                tokenHash,
                UUID.randomUUID(),
                Instant.now().plus(Duration.ofDays(7)));
        refreshTokenRepository.save(entity);
        return new AuthResponse(accessToken,rawRefreshToken,"Bearer",jwtService.getAccessTokenTtlSeconds());
    }

    @Transactional(noRollbackFor= TokenReuseException.class)
    public AuthResponse refresh(String rawRefreshToken){
        String tokenHash=TokenUtils.sha256Hex(rawRefreshToken);
        Instant now=Instant.now();
        RefreshToken existing=refreshTokenRepository.findTokenHashForUpdate(tokenHash)
                .orElseThrow(()->new AuthenticationException("Invalid Token"));
        if(existing.getReplacedBy()!=null){
            refreshTokenRepository.revokeFamily(existing.getFamilyId(),now);
            throw new TokenReuseException("Refresh token reuse detected");
        }
        if(existing.getRevokedAt()!=null || !existing.getExpiresAt().isAfter(now)){
            throw new AuthenticationException("Invalid or Expired Token");
        }

        User user=userRepository.findById(existing.getUserId())
                .filter(u -> u.getStatus()==UserStatus.ACTIVE)
                .orElseThrow(()->new AuthenticationException("Account Inactive"));
        String newRawRefresh=TokenUtils.generateOpaqueToken();
        RefreshToken next=new RefreshToken(
                user.getId(),
                TokenUtils.sha256Hex(newRawRefresh),
                existing.getFamilyId(),
                now.plus(Duration.ofDays(7)));
        refreshTokenRepository.save(next);
        existing.markReplacedBy(next.getId(), now);

        String accessToken=jwtService.generateAccessToken(user,user.getRoles());
        return new AuthResponse(accessToken,newRawRefresh,"Bearer",jwtService.getAccessTokenTtlSeconds());
    }


}

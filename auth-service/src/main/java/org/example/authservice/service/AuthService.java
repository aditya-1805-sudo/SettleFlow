package org.example.authservice.service;

import jakarta.transaction.Transactional;
import org.example.authservice.Exception.AuthenticationException;
import org.example.authservice.dto.RegistrationRequest;
import org.example.authservice.models.User;
import org.example.authservice.models.UserStatus;
import org.example.authservice.repository.UserRepository;
import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public AuthService(UserRepository userRepository,PasswordEncoder passwordEncoder){
        this.userRepository=userRepository;
        this.passwordEncoder=passwordEncoder;
    }
    @Transactional
    public void CreateUser(RegistrationRequest request){
        String email= request.email().trim().toLowerCase(Locale.ROOT);
        Optional<User> existingUser=userRepository.getUserByEmail(email);
        if(existingUser.isPresent()){
            throw new AuthenticationException("User Already Exists");
        }
        String hash=passwordEncoder.encode(request.password());
        try {
            userRepository.saveAndFlush(new User(request.email(), hash, UserStatus.ACTIVE, Timestamp.from(Instant.now())));
        }
        catch (DataIntegrityViolationException e){
            if(isEmailViolation(e)){
                throw new AuthenticationException("User Already Exists");
            }
            throw e;
        }
    }

    private boolean isEmailViolation(Throwable ex){
        for(Throwable curr=ex;curr!=null;curr=curr.getCause()){
            if(curr instanceof PSQLException psql && "23505".equals(psql.getSQLState())){
                ServerErrorMessage err=psql.getServerErrorMessage();
                if(err==null    || err.getConstraint()==null){
                    return true;
                }
                return err.getConstraint().contains("email");
            }
        }
        return false;
    }
}

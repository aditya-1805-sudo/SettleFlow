package org.example.authservice.Controller;


import jakarta.validation.Valid;
import org.example.authservice.Exception.AuthenticationException;
import org.example.authservice.dto.RefreshRequest;
import org.example.authservice.dto.RegistrationRequest;
import org.example.authservice.models.AuthResponse;
import org.example.authservice.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService){
        this.authService=authService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegistrationRequest request){
        if(request.email()==null    ||  !request.email().endsWith(".com")){
            throw new AuthenticationException("Enter Correct Email");
        }
        if(request.password()==null || request.password().length()<8){
            throw new AuthenticationException("Password is invalid");
        }
        authService.CreateUser(request);
        return new ResponseEntity<>("User created",HttpStatus.OK);
    }
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody RegistrationRequest request){
        if(request.email()==null    ||  !request.email().endsWith(".com")){
            throw new AuthenticationException("Enter Correct Email");
        }
        if(request.password()==null || request.password().length()<8){
            throw new AuthenticationException("Password is invalid");
        }
        AuthResponse authResponse=authService.login(request);
        return new ResponseEntity<>(authResponse,HttpStatus.valueOf(200));
    }
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@RequestBody @Valid RefreshRequest refreshRequest){
        String refreshToken=refreshRequest.refreshToken();
        if(refreshToken==null  || refreshToken.isEmpty()){
            throw new AuthenticationException("Invalid Refresh Token");
        }
        return new ResponseEntity<>(authService.refresh(refreshRequest.refreshToken()),HttpStatus.valueOf(200));
    }
}

package org.example.authservice.Controller;


import org.example.authservice.Exception.AuthenticationException;
import org.example.authservice.dto.RegistrationRequest;
import org.example.authservice.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}

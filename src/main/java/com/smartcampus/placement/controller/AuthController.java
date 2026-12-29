package com.smartcampus.placement.controller;

import com.smartcampus.placement.dto.LoginRequest;
import com.smartcampus.placement.dto.LoginResponse;
import com.smartcampus.placement.dto.StudentRequest;
import com.smartcampus.placement.dto.StudentResponse;
import com.smartcampus.placement.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(jakarta.servlet.http.HttpServletRequest http, @Valid @RequestBody LoginRequest request) {
        LoginResponse user = authService.login(request);
        if(http.getSession(false)!=null) http.getSession().invalidate();
        var session = http.getSession(true);
        session.setAttribute("uid",user.getId());
        session.setAttribute("role",user.getRole());
        session.setAttribute("token",user.getToken());
        return ResponseEntity.ok(user);
    }

    @PostMapping("/logout")
    public void logout(jakarta.servlet.http.HttpSession session){session.invalidate();}

    @PostMapping("/register")
    public ResponseEntity<StudentResponse> register(@Valid @RequestBody StudentRequest request) {
        return new ResponseEntity<>(authService.register(request), HttpStatus.CREATED);
    }
}

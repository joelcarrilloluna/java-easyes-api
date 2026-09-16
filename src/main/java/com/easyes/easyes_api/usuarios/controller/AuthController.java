package com.easyes.easyes_api.usuarios.controller;

import com.easyes.easyes_api.usuarios.dto.LoginRequestDTO;
import com.easyes.easyes_api.usuarios.dto.LoginResponseDTO;
import com.easyes.easyes_api.usuarios.dto.RegistoRequestDTO;
import com.easyes.easyes_api.usuarios.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid LoginRequestDTO dto){
        LoginResponseDTO response = authService.login(dto);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/registro")
    public ResponseEntity<LoginResponseDTO> registro(@RequestBody @Valid RegistoRequestDTO dto) {
        LoginResponseDTO response = authService.registro(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    //GET http://localhost:8080/api/v1/auth/hash
    @GetMapping("/hash")
    public String generarHash() {
        return passwordEncoder.encode("easyes26");
    }



}

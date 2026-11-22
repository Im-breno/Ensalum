package com.ensalum.controller;

import com.ensalum.dto.LoginRequestDto;
import com.ensalum.dto.LoginResponseDto;
import com.ensalum.exception.BadRequestException;
import com.ensalum.service.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
@RequiredArgsConstructor
public class LoginController {

    private final LoginService loginService;

    @PostMapping("/visitante")
    public ResponseEntity<LoginResponseDto> loginVisitante() {
        return ResponseEntity.ok(loginService.loginVisitante());
    }

    @PostMapping
    public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto dto) throws BadRequestException {
        return ResponseEntity.ok(loginService.login(dto));
    }
}

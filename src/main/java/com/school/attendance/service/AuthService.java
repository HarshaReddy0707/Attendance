package com.school.attendance.service;

import com.school.attendance.dto.LoginRequest;
import com.school.attendance.dto.LoginResponse;
import com.school.attendance.model.Teacher;
import com.school.attendance.repository.TeacherRepository;
import com.school.attendance.security.JwtUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {

        // Authenticate
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getMobile(),
                        request.getPassword()
                )
        );

        // Get teacher
        Teacher teacher = teacherRepository
                .findByMobile(request.getMobile())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Generate token
        String token = jwtUtil.generateToken(
                teacher.getMobile(),
                teacher.getRole()
        );

        return new LoginResponse(token, teacher.getRole());
    }
}
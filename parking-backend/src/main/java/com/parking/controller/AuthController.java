package com.parking.controller;

import com.parking.dto.LoginRequest;
import com.parking.dto.RegisterRequest;
import com.parking.service.UserService;
import com.parking.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result login(@RequestBody LoginRequest request) {
        try {
            return Result.success(userService.login(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result register(@RequestBody RegisterRequest request) {
        try {
            return Result.success(userService.register(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

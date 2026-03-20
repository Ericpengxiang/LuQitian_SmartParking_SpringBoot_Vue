package com.parking.controller;

import com.parking.dto.ReservationRequest;
import com.parking.entity.Reservation;
import com.parking.entity.User;
import com.parking.service.ReservationService;
import com.parking.service.UserService;
import com.parking.utils.JwtUtil;
import com.parking.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/my")
    public Result myReservations(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        List<Reservation> list = reservationService.listByUserId(userId);
        return Result.success(list);
    }

    @GetMapping
    public Result listAll(@RequestParam(required = false) Integer status) {
        List<Reservation> list = reservationService.listAll(status);
        return Result.success(list);
    }

    @PostMapping
    public Result create(@RequestBody ReservationRequest req, HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            Reservation reservation = reservationService.create(userId, req);
            return Result.success(reservation);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/cancel")
    public Result cancel(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = getUserIdFromToken(request);
            reservationService.cancel(id, userId);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/cancel-admin")
    public Result cancelByAdmin(@PathVariable Long id) {
        try {
            reservationService.cancelByAdmin(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private Long getUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        String username = jwtUtil.getUsernameFromToken(token);
        User user = userService.getByUsername(username);
        return user != null ? user.getId() : null;
    }
}

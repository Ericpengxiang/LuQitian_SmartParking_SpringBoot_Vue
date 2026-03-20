package com.parking.controller;

import com.parking.entity.OrderInfo;
import com.parking.entity.User;
import com.parking.service.OrderInfoService;
import com.parking.service.UserService;
import com.parking.utils.JwtUtil;
import com.parking.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderInfoService orderInfoService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/my")
    public Result myOrders(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        List<OrderInfo> list = orderInfoService.listByUserId(userId);
        return Result.success(list);
    }

    @GetMapping
    public Result listAll(@RequestParam(required = false) Integer payStatus) {
        List<OrderInfo> list = orderInfoService.listAll(payStatus);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(orderInfoService.getById(id));
    }

    @PutMapping("/{id}/pay")
    public Result updatePayStatus(@PathVariable Long id, @RequestParam Integer payStatus) {
        try {
            orderInfoService.updatePayStatus(id, payStatus);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/complete")
    public Result complete(@PathVariable Long id, @RequestParam String exitTime) {
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            java.util.Date exit = sdf.parse(exitTime);
            orderInfoService.complete(id, exit);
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

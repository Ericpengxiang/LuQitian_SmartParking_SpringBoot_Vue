package com.parking.controller;

import com.parking.dto.UserVO;
import com.parking.service.UserService;
import com.parking.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public Result list(@RequestParam(required = false) String username,
                      @RequestParam(required = false) String role) {
        List<UserVO> list = userService.listVO(username, role);
        return Result.success(list);
    }

    @PutMapping("/{id}/status")
    public Result updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            userService.updateStatus(id, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

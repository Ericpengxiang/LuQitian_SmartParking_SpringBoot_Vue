package com.parking.controller;

import com.parking.entity.ParkingSpace;
import com.parking.service.ParkingSpaceService;
import com.parking.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spaces")
public class ParkingSpaceController {

    @Autowired
    private ParkingSpaceService parkingSpaceService;

    @GetMapping
    public Result list(@RequestParam(required = false) Integer status,
                       @RequestParam(required = false) Integer floor) {
        List<ParkingSpace> list = parkingSpaceService.list(status, floor);
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return Result.success(parkingSpaceService.getById(id));
    }

    @PostMapping
    public Result add(@RequestBody ParkingSpace parkingSpace) {
        try {
            parkingSpaceService.add(parkingSpace);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result update(@PathVariable Long id, @RequestBody ParkingSpace parkingSpace) {
        try {
            parkingSpace.setId(id);
            parkingSpaceService.update(parkingSpace);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/status")
    public Result updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            parkingSpaceService.updateStatus(id, status);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        try {
            parkingSpaceService.delete(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}

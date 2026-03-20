package com.parking.controller;

import com.parking.service.StatisticsService;
import com.parking.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @GetMapping("/dashboard")
    public Result dashboard() {
        Map<String, Object> data = statisticsService.getDashboard();
        return Result.success(data);
    }

    @GetMapping("/revenue")
    public Result revenue(@RequestParam(defaultValue = "7") int days) {
        List<Map<String, Object>> data = statisticsService.getDailyRevenue(days);
        return Result.success(data);
    }

    @GetMapping("/reservations")
    public Result reservations(@RequestParam(defaultValue = "7") int days) {
        List<Map<String, Object>> data = statisticsService.getReservationTrend(days);
        return Result.success(data);
    }
}

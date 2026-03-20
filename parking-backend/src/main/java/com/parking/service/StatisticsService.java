package com.parking.service;

import com.parking.entity.OrderInfo;
import com.parking.entity.ParkingSpace;
import com.parking.entity.Reservation;
import com.parking.mapper.OrderInfoMapper;
import com.parking.mapper.ParkingSpaceMapper;
import com.parking.mapper.ReservationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    @Autowired
    private ParkingSpaceMapper parkingSpaceMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    public Map<String, Object> getDashboard() {
        Map<String, Object> result = new HashMap<>();

        List<ParkingSpace> allSpaces = parkingSpaceMapper.selectAll(null, null);
        int total = allSpaces.size();
        int occupied = 0;
        int reserved = 0;
        for (ParkingSpace space : allSpaces) {
            if (space.getStatus() == 1) occupied++;
            if (space.getStatus() == 2) reserved++;
        }
        int free = total - occupied - reserved;
        double utilization = total > 0 ? (occupied * 100.0 / total) : 0;

        result.put("totalSpaces", total);
        result.put("freeSpaces", free);
        result.put("occupiedSpaces", occupied);
        result.put("reservedSpaces", reserved);
        result.put("utilizationRate", Math.round(utilization * 100) / 100.0);

        List<OrderInfo> orders = orderInfoMapper.selectAll(null);
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderInfo order : orders) {
            if (order.getAmount() != null && order.getPayStatus() == 1) {
                totalAmount = totalAmount.add(order.getAmount());
            }
        }
        result.put("totalRevenue", totalAmount);

        List<Reservation> reservations = reservationMapper.selectAll(null);
        int completedReservations = 0;
        for (Reservation r : reservations) {
            if (r.getStatus() == 1) completedReservations++;
        }
        result.put("totalReservations", reservations.size());
        result.put("completedReservations", completedReservations);

        return result;
    }

    public List<Map<String, Object>> getDailyRevenue(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -days);
        Date startDate = cal.getTime();
        Date endDate = new Date();
        List<OrderInfo> orders = orderInfoMapper.selectByDateRange(startDate, endDate);

        Map<String, BigDecimal> dailyMap = new HashMap<>();
        cal.setTime(startDate);
        for (int i = 0; i <= days; i++) {
            String key = String.format("%tF", cal);
            dailyMap.put(key, BigDecimal.ZERO);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        for (OrderInfo order : orders) {
            if (order.getAmount() != null && order.getPayStatus() == 1 && order.getCreateTime() != null) {
                String key = String.format("%tF", order.getCreateTime());
                if (dailyMap.containsKey(key)) {
                    dailyMap.put(key, dailyMap.get(key).add(order.getAmount()));
                }
            }
        }

        cal.setTime(startDate);
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (int i = 0; i <= days; i++) {
            Map<String, Object> item = new HashMap<>();
            String dateStr = String.format("%tF", cal);
            item.put("date", dateStr);
            item.put("amount", dailyMap.get(dateStr));
            result.add(item);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return result;
    }

    public List<Map<String, Object>> getReservationTrend(int days) {
        List<Reservation> reservations = reservationMapper.selectAll(null);
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, -days);
        Date startDate = cal.getTime();

        Map<String, Integer> dailyMap = new HashMap<>();
        cal.setTime(startDate);
        for (int i = 0; i <= days; i++) {
            String key = String.format("%tF", cal);
            dailyMap.put(key, 0);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }

        for (Reservation r : reservations) {
            if (r.getCreateTime() != null && !r.getCreateTime().before(startDate)) {
                String key = String.format("%tF", r.getCreateTime());
                if (dailyMap.containsKey(key)) {
                    dailyMap.put(key, dailyMap.get(key) + 1);
                }
            }
        }

        cal.setTime(startDate);
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (int i = 0; i <= days; i++) {
            Map<String, Object> item = new HashMap<>();
            String dateStr = String.format("%tF", cal);
            item.put("date", dateStr);
            item.put("count", dailyMap.get(dateStr));
            result.add(item);
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return result;
    }
}

package com.parking.service;

import com.parking.entity.OrderInfo;
import com.parking.mapper.OrderInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Service
public class OrderInfoService {

    @Autowired
    private OrderInfoMapper orderInfoMapper;

    private static final BigDecimal RATE_PER_HOUR = new BigDecimal("5.00");

    public List<OrderInfo> listByUserId(Long userId) {
        return orderInfoMapper.selectByUserId(userId);
    }

    public List<OrderInfo> listAll(Integer payStatus) {
        return orderInfoMapper.selectAll(payStatus);
    }

    public OrderInfo create(Long userId, Long spaceId, Long reservationId, Date entryTime) {
        OrderInfo order = new OrderInfo();
        order.setUserId(userId);
        order.setSpaceId(spaceId);
        order.setReservationId(reservationId);
        order.setEntryTime(entryTime);
        order.setDuration(0);
        order.setAmount(BigDecimal.ZERO);
        order.setPayStatus(0);
        orderInfoMapper.insert(order);
        return order;
    }

    public void complete(Long id, Date exitTime) {
        OrderInfo order = orderInfoMapper.selectById(id);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        long durationMs = exitTime.getTime() - order.getEntryTime().getTime();
        int duration = (int) (durationMs / 60000);
        BigDecimal amount = RATE_PER_HOUR.multiply(new BigDecimal(duration)).divide(new BigDecimal(60), 2, RoundingMode.HALF_UP);
        order.setExitTime(exitTime);
        order.setDuration(duration);
        order.setAmount(amount);
        orderInfoMapper.update(order);
    }

    public void updatePayStatus(Long id, Integer payStatus) {
        orderInfoMapper.updatePayStatus(id, payStatus);
    }

    public OrderInfo getById(Long id) {
        return orderInfoMapper.selectById(id);
    }

    public List<OrderInfo> listByDateRange(Date startDate, Date endDate) {
        return orderInfoMapper.selectByDateRange(startDate, endDate);
    }
}

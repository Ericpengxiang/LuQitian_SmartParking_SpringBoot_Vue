package com.parking.service;

import com.parking.dto.ReservationRequest;
import com.parking.entity.ParkingSpace;
import com.parking.entity.Reservation;
import com.parking.mapper.ParkingSpaceMapper;
import com.parking.mapper.ReservationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private ParkingSpaceMapper parkingSpaceMapper;

    public List<Reservation> listByUserId(Long userId) {
        return reservationMapper.selectByUserId(userId);
    }

    public List<Reservation> listAll(Integer status) {
        return reservationMapper.selectAll(status);
    }

    public Reservation create(Long userId, ReservationRequest request) {
        ParkingSpace space = parkingSpaceMapper.selectById(request.getSpaceId());
        if (space == null) {
            throw new RuntimeException("车位不存在");
        }
        if (space.getStatus() != 0) {
            throw new RuntimeException("该车位当前不可预约");
        }
        if (request.getStartTime().after(request.getEndTime())) {
            throw new RuntimeException("开始时间不能晚于结束时间");
        }
        int count = reservationMapper.countBySpaceIdAndTimeRange(
                request.getSpaceId(), request.getStartTime(), request.getEndTime(), null);
        if (count > 0) {
            throw new RuntimeException("该时间段车位已被预约");
        }
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setSpaceId(request.getSpaceId());
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setStatus(0);
        reservationMapper.insert(reservation);
        parkingSpaceMapper.updateStatus(request.getSpaceId(), 2);
        return reservation;
    }

    public void cancel(Long id, Long userId) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        if (reservation.getStatus() != 0) {
            throw new RuntimeException("该预约无法取消");
        }
        reservationMapper.updateStatus(id, 2);
        parkingSpaceMapper.updateStatus(reservation.getSpaceId(), 0);
    }

    public void cancelByAdmin(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        if (reservation.getStatus() == 0) {
            reservationMapper.updateStatus(id, 2);
            parkingSpaceMapper.updateStatus(reservation.getSpaceId(), 0);
        }
    }
}

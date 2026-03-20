package com.parking.service;

import com.parking.entity.ParkingSpace;
import com.parking.mapper.ParkingSpaceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ParkingSpaceService {

    @Autowired
    private ParkingSpaceMapper parkingSpaceMapper;

    public List<ParkingSpace> list(Integer status, Integer floor) {
        return parkingSpaceMapper.selectAll(status, floor);
    }

    public ParkingSpace getById(Long id) {
        return parkingSpaceMapper.selectById(id);
    }

    public void add(ParkingSpace parkingSpace) {
        if (parkingSpaceMapper.selectBySpaceNo(parkingSpace.getSpaceNo()) != null) {
            throw new RuntimeException("车位编号已存在");
        }
        if (parkingSpace.getStatus() == null) {
            parkingSpace.setStatus(0);
        }
        parkingSpaceMapper.insert(parkingSpace);
    }

    public void update(ParkingSpace parkingSpace) {
        parkingSpaceMapper.update(parkingSpace);
    }

    public void updateStatus(Long id, Integer status) {
        parkingSpaceMapper.updateStatus(id, status);
    }

    public void delete(Long id) {
        parkingSpaceMapper.deleteById(id);
    }
}

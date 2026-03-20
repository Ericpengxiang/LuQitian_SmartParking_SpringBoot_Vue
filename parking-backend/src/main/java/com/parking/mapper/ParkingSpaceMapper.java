package com.parking.mapper;

import com.parking.entity.ParkingSpace;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ParkingSpaceMapper {
    List<ParkingSpace> selectAll(@Param("status") Integer status, @Param("floor") Integer floor);
    ParkingSpace selectById(@Param("id") Long id);
    ParkingSpace selectBySpaceNo(@Param("spaceNo") String spaceNo);
    int insert(ParkingSpace parkingSpace);
    int update(ParkingSpace parkingSpace);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int deleteById(@Param("id") Long id);
}

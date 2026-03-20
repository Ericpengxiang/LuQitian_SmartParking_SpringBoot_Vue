package com.parking.mapper;

import com.parking.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface ReservationMapper {
    List<Reservation> selectByUserId(@Param("userId") Long userId);
    List<Reservation> selectAll(@Param("status") Integer status);
    Reservation selectById(@Param("id") Long id);
    int insert(Reservation reservation);
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    int countBySpaceIdAndTimeRange(@Param("spaceId") Long spaceId, @Param("startTime") Date startTime,
                                   @Param("endTime") Date endTime, @Param("excludeId") Long excludeId);
}

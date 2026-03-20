package com.parking.mapper;

import com.parking.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface OrderInfoMapper {
    List<OrderInfo> selectByUserId(@Param("userId") Long userId);
    List<OrderInfo> selectAll(@Param("payStatus") Integer payStatus);
    OrderInfo selectById(@Param("id") Long id);
    int insert(OrderInfo orderInfo);
    int update(OrderInfo orderInfo);
    int updatePayStatus(@Param("id") Long id, @Param("payStatus") Integer payStatus);
    List<OrderInfo> selectByDateRange(@Param("startDate") Date startDate, @Param("endDate") Date endDate);
}

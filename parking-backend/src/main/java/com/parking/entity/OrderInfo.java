package com.parking.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class OrderInfo {
    private Long id;
    private Long userId;
    private Long spaceId;
    private Long reservationId;
    private Date entryTime;
    private Date exitTime;
    private Integer duration;
    private BigDecimal amount;
    private Integer payStatus;  // 0未支付 1已支付
    private Date createTime;
}

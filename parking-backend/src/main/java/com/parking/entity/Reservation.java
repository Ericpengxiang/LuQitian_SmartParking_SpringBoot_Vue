package com.parking.entity;

import lombok.Data;

import java.util.Date;

@Data
public class Reservation {
    private Long id;
    private Long userId;
    private Long spaceId;
    private Date startTime;
    private Date endTime;
    private Integer status;  // 0待使用 1已完成 2已取消
    private Date createTime;
}

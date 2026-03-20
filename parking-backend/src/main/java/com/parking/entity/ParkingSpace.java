package com.parking.entity;

import lombok.Data;

import java.util.Date;

@Data
public class ParkingSpace {
    private Long id;
    private String spaceNo;
    private Integer floor;
    private Integer status;  // 0空闲 1占用 2预约中
    private Date createTime;
}

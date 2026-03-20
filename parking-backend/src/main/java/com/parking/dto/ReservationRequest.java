package com.parking.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ReservationRequest {
    private Long spaceId;
    private Date startTime;
    private Date endTime;
}

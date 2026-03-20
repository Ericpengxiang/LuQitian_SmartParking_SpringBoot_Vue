package com.parking.dto;

import lombok.Data;

import java.util.Date;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String role;
    private String phone;
    private Integer status;
    private Date createTime;
}

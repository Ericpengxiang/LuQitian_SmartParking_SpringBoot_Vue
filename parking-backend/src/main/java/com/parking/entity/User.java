package com.parking.entity;

import lombok.Data;

import java.util.Date;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String role;
    private String phone;
    private Integer status;
    private Date createTime;
}

package com.example.personalproject.dto;

import java.io.Serializable;

import lombok.Data;
@Data
public class LoginUserDTO implements Serializable {
    private int memberId;
    private String memberLoginId;
    private String memberNickName;

    // 생성자, getter, setter
}
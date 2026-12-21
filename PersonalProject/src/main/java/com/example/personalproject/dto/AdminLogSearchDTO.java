package com.example.personalproject.dto;

import lombok.Data;

//관리 로그 조회 조건을 정의하는 DTO
@Data
public class AdminLogSearchDTO {
    String actionType = "";   // 빈 값이면 전체 조회
    int page = 1;
    int size = 10;

    public int getOffset() {
        return (page - 1) * size;
    }
}
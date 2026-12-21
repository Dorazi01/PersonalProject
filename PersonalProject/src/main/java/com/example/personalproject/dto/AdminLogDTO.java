package com.example.personalproject.dto;

import lombok.Data;

@Data
public class AdminLogDTO {
    int logId;
    int adminId;
    String adminNickname;   // MEMBER JOIN으로 가져옴
    String actionType;
    String targetType;
    int targetId;
    String reason;
    String detail;
    String actionDate;      // TO_CHAR로 문자열 변환
}
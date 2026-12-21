package com.example.personalproject.dto;

import java.util.List;

import lombok.Data;

@Data
public class AdminLogPageDTO {
    List<AdminLogDTO> logs;
    int totalCount;
    int page;
    int size;
    int totalPages;
}
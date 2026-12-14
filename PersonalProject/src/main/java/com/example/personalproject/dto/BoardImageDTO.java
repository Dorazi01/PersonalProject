package com.example.personalproject.dto;

import lombok.Data;

@Data
public class BoardImageDTO {
    int imageId;
    int boardId;
    String imagePath;
    int imageOrder;
}
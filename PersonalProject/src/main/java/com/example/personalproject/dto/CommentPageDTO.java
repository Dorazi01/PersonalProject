package com.example.personalproject.dto;

import java.util.List;

import lombok.Data;

@Data
public class CommentPageDTO {
    List<CommentDTO> comments;
    int totalCount;
    int page;
    int size;
    int totalPages;
}
package com.example.personalproject.dto;

import java.util.List;

import lombok.Data;

@Data
public class BoardPageDTO {
    List<BoardDTO> boards;   // 현재 페이지의 게시글 목록
    int totalCount;          // 검색 조건에 맞는 전체 게시글 수
    int page;                // 현재 페이지 번호
    int size;                // 페이지당 게시글 수
    int totalPages;          // 전체 페이지 수 (서비스에서 계산)
}
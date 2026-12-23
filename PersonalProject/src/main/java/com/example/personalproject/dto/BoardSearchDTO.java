package com.example.personalproject.dto;

import lombok.Data;

@Data
public class BoardSearchDTO {
    String type = "제목+내용";   // "제목+내용" 또는 "작성자"
    String keyword = "";
    int page = 1;
    int size = 10;
    int categoryId = 0;   // 0이면 전체

    // 매퍼의 OFFSET 계산용 (DB 컬럼이 아님)
    public int getOffset() {
        return (page - 1) * size;
    }
}
package com.example.personalproject.dto;

import lombok.Data;

@Data
public class CommentDTO {
    int commentId;
    int boardId;
    int memberId;
    Integer parentId;          // 최상위 댓글이면 null
    String commentContent;
    String commentDate;        // TO_CHAR로 문자열 변환
    String isDeleted;          // 'Y' / 'N'
    String memberNickname;     // JOIN으로 가져옴
}
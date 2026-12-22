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
    
    Integer logId;
//    조인 속성 : 운영자가 임의로 삭제한 로그 Id를 가져옴 / 작성자 임의 삭제시 null을 받을 수 있게 Integer로 선언
}
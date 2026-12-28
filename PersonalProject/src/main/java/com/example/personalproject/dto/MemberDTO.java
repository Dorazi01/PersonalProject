package com.example.personalproject.dto;

import lombok.Data;

@Data
public class MemberDTO {
	private int memberId;
	private String memberLoginId;
	private String memberPwd;
	private String memberNickname;
	private String memberJoinDate;
	private String memberRole;
	private String blockedUntil;
	
	int boardCount;          // 작성 글 수 (서브쿼리)
    int commentCount;        // 작성 댓글 수 (서브쿼리)

}

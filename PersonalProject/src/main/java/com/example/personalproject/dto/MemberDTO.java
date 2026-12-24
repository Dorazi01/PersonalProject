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

}

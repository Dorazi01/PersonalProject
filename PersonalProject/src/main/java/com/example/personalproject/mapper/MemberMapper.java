package com.example.personalproject.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.personalproject.dto.MemberDTO;

@Mapper
public interface MemberMapper {
	
	public void insertMember(MemberDTO memberDTO);
	
//	로그인 SQL 제작 (아이디와 비밀번호가 일치하는 회원 조회)
	MemberDTO selectLoginMember(@Param("memberLoginId") String memberLoginId,
            @Param("memberPwd") String memberPwd);
	
	MemberDTO selectMemberInfo(@Param("memberId") int memberId);
	// 유저 정보 모달창에 띄울 사람 가져오기

	MemberDTO selectMemberRoleById(@Param("memberId") int memberId);
	//멤버 역할 가져오기
	
	String selectBlockedUntil(@Param("memberId") int memberId);
	//타임아웃 날짜 가져오기

}

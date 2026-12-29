package com.example.personalproject.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.personalproject.dto.MemberDTO;

@Mapper
public interface MemberMapper {
	
	public void insertMember(MemberDTO memberDTO);
	
//	로그인 SQL 제작 (아이디와 비밀번호가 일치하는 회원 조회)
	MemberDTO selectLoginMember(@Param("memberLoginId") String memberLoginId,
            @Param("memberPwd") String memberPwd);
	
	int countMemberByLoginId(@Param("memberLoginId") String memberLoginId);
	// 회원가입 아이디 중복 검사
	
	MemberDTO selectMemberInfo(@Param("memberId") int memberId);
	// 유저 정보 모달창에 띄울 사람 가져오기

	MemberDTO selectMemberRoleById(@Param("memberId") int memberId);
	// 멤버 역할 가져오기
	
	String selectBlockedUntil(@Param("memberId") int memberId);
	// 타임아웃 날짜 가져오기
	
	int updateWithdrawRequest(@Param("memberId") int memberId);
	// 회원 탈퇴 요청
	
	MemberDTO selectMemberPwdCheck(@Param("memberId") int memberId, @Param("pwd") String pwd);
	// 탈퇴할 회원의 비밀번호 재확인
	
	int updateNickname(@Param("memberId") int memberId, @Param("nickname") String nickname);
	// 회원 정보 수정 : 닉네임

	int updatePassword(@Param("memberId") int memberId, @Param("pwd") String pwd);
	// 회원 정보 수정 : 비밀번호
	
	
	
	
	
	//회원 탈퇴 처리용
	
	
	
	
	
	
	
	
	
	
	
}







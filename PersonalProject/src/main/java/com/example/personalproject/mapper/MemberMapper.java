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
	
	

}

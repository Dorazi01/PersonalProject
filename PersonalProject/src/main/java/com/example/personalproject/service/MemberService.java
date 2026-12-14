package com.example.personalproject.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.personalproject.dto.MemberDTO;
import com.example.personalproject.mapper.MemberMapper;

import jakarta.servlet.http.HttpSession;

@Service
public class MemberService {
	
	@Autowired
	private MemberMapper memberMapper;
	
	
	public void join(MemberDTO memberDTO) {
		memberMapper.insertMember(memberDTO);
	}
	
	
	
	
	public MemberDTO getLoginMember(String memberLoginId, String memberPwd) {
		
		
		
		return memberMapper.selectLoginMember(memberLoginId, memberPwd);
		
	}

}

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
	
	
	// 회원 정보 조회 (글/댓글 수 포함). 공개/관리자 공통 조회이며 응답 가공은 컨트롤러에서 한다.
    public MemberDTO getMemberInfo(int memberId) {
        MemberDTO member = memberMapper.selectMemberInfo(memberId);
        if (member == null) {
            throw new IllegalArgumentException("존재하지 않는 회원입니다.");
        }
        return member;
    }

}

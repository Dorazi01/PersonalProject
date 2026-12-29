package com.example.personalproject.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.personalproject.dto.MemberDTO;
import com.example.personalproject.mapper.MemberMapper;

@Service
public class MemberService {
	
	@Autowired
	private MemberMapper memberMapper;
	
	
	public void join(MemberDTO memberDTO) {
	    if (memberMapper.countMemberByLoginId(memberDTO.getMemberLoginId()) > 0) {
	        throw new IllegalArgumentException("이미 사용 중이거나 탈퇴한 아이디입니다.");
	    }
	    memberMapper.insertMember(memberDTO);
	}

	//	추가 : 아이디 중복 확인
	
	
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
    
    
    @Transactional
    public void requestWithdraw(int memberId, String currentPwd) {
        if (currentPwd == null || currentPwd.isBlank()) {
            throw new IllegalArgumentException("비밀번호를 입력해 주세요.");
        }
        if (memberMapper.selectMemberPwdCheck(memberId, currentPwd) == null) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
        }
        if (memberMapper.updateWithdrawRequest(memberId) == 0) {
            throw new IllegalArgumentException("이미 탈퇴 요청 중이거나 탈퇴 처리된 회원입니다.");
        }
    }
    
    
 // 마이페이지 조회 (본인 정보, 아이디 포함)
    public MemberDTO getMyPage(int memberId) {
        return getMemberInfo(memberId);
    }

    @Transactional
    public void updateNickname(int memberId, String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("닉네임을 입력해 주세요.");
        }
        String name = nickname.trim();
        if (name.length() > 20) {
            throw new IllegalArgumentException("닉네임은 20자 이하여야 합니다.");
        }
        if (memberMapper.updateNickname(memberId, name) == 0) {
            throw new IllegalArgumentException("회원 정보를 수정할 수 없습니다.");
        }
    }

    @Transactional
    public void updatePassword(int memberId, String currentPwd, String newPwd) {
        if (currentPwd == null || currentPwd.isBlank()) {
            throw new IllegalArgumentException("현재 비밀번호를 입력해 주세요.");
        }
        if (newPwd == null || newPwd.length() < 7) {
            throw new IllegalArgumentException("새 비밀번호는 8자 이상이어야 합니다.");
        }
        if (memberMapper.selectMemberPwdCheck(memberId, currentPwd) == null) {
            throw new IllegalArgumentException("현재 비밀번호가 일치하지 않습니다.");
        }
        memberMapper.updatePassword(memberId, newPwd);
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    

}

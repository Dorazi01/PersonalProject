package com.example.personalproject.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.personalproject.dto.MemberDTO;
import com.example.personalproject.service.MemberService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/member")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @PostMapping("/join")
    public ResponseEntity<?> join(@RequestBody MemberDTO memberDTO) {
        try {
            memberService.join(memberDTO);
            return ResponseEntity.ok("success");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody MemberDTO dto, HttpSession session) {
        MemberDTO loginMember = memberService.getLoginMember(dto.getMemberLoginId(), dto.getMemberPwd());

        if (loginMember == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        session.setAttribute("loginUser", loginMember);
        return ResponseEntity.ok(loginMember);
    }

    //세션에 유저 정보를 저장함
    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Object attr = session.getAttribute("loginUser");

        if (!(attr instanceof MemberDTO loginUser)) {
            return ResponseEntity.ok().body(null);   // 비로그인도 정상 응답
        }

        loginUser.setMemberPwd(null);   // 응답에 비밀번호 제외
        return ResponseEntity.ok(loginUser);
    }
    
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok("success");
    }
    
 // 일반 사용자 공개 정보 (아이디, 타임아웃 제외)
    @GetMapping("/{memberId}")
    public ResponseEntity<?> memberPublicInfo(@PathVariable("memberId") int memberId) {
        try {
            MemberDTO m = memberService.getMemberInfo(memberId);
            m.setMemberLoginId(null);
            m.setBlockedUntil(null);
            m.setMemberPwd(null);
            return ResponseEntity.ok(m);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    
    // 삭제 요청
    @PostMapping("/withdraw")
    public ResponseEntity<?> requestWithdraw(@RequestBody Map<String, String> body, HttpSession session) {
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        // 삭제 시도
        try {
            memberService.requestWithdraw(loginUser.getMemberId(), body.get("currentPwd"));
            //세션 로그아웃
            session.invalidate();
            return ResponseEntity.ok("success");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
 // 마이페이지 조회
    @GetMapping("/mypage")
    public ResponseEntity<?> mypage(HttpSession session) {
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        return ResponseEntity.ok(memberService.getMyPage(loginUser.getMemberId()));
    }

    // 닉네임 수정 (세션 갱신 포함)
    @PutMapping("/mypage/nickname")
    public ResponseEntity<?> updateNickname(@RequestBody Map<String, String> body, HttpSession session) {
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        try {
            memberService.updateNickname(loginUser.getMemberId(), body.get("nickname"));
            loginUser.setMemberNickname(body.get("nickname").trim());
            return ResponseEntity.ok("success");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 비밀번호 변경
    @PutMapping("/mypage/password")
    public ResponseEntity<?> updatePassword(@RequestBody Map<String, String> body, HttpSession session) {
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        try {
            memberService.updatePassword(loginUser.getMemberId(), body.get("currentPwd"), body.get("newPwd"));
            return ResponseEntity.ok("success");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    
    
}
package com.example.personalproject.interceptor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.personalproject.dto.MemberDTO;
import com.example.personalproject.mapper.MemberMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class WriteBlockInterceptor implements HandlerInterceptor {

    @Autowired
    private MemberMapper memberMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 작성(POST)만 검사. 조회, 추천, 삭제 등은 통과
        if (!"POST".equals(request.getMethod())) return true;

        HttpSession session = request.getSession(false);
        Object attr = (session == null) ? null : session.getAttribute("loginUser");
        // 비로그인은 컨트롤러에서 401 처리
        if (!(attr instanceof MemberDTO loginUser)) return true;

        // 세션 값은 갱신되지 않으므로 DB 기준으로 확인
        String blockedUntil = memberMapper.selectBlockedUntil(loginUser.getMemberId());
        if (blockedUntil != null) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("text/plain;charset=UTF-8");
            response.getWriter().write("타임아웃 중입니다. 해제 시각: " + blockedUntil);
            return false;
        }
        return true;
    }
}
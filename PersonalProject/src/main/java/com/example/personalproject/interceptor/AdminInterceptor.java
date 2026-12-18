package com.example.personalproject.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.example.personalproject.dto.MemberDTO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

//요청을 가로채갈 인터셉터 지정
@Component
public class AdminInterceptor implements HandlerInterceptor {
		
		
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        Object attr = (session == null) ? null : session.getAttribute("loginUser");
				//로그인 되어있으면 로그인된 유저 정보 가져오기
				
				
        if (!(attr instanceof MemberDTO loginUser)) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        //유저 정보가 없음(로그인X)
        
        if (!"ADMIN".equals(loginUser.getMemberRole())) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        //어드민이 아님
        
        return true;
    }
}
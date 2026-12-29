package com.example.personalproject.controller;

import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.personalproject.dto.AdminLogDTO;
import com.example.personalproject.dto.AdminLogSearchDTO;
import com.example.personalproject.dto.BoardPageDTO;
import com.example.personalproject.dto.MemberDTO;
import com.example.personalproject.service.AdminService;
import com.example.personalproject.service.BoardService;
import com.example.personalproject.service.CategoryService;
import com.example.personalproject.service.MemberService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private BoardService boardService;
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private CategoryService categoryService;

    
    // 인터셉터가 운영자 여부를 먼저 검사하므로 여기서 검사할 필요가 없어짐
    @GetMapping("/boards/deleted")
    public ResponseEntity<BoardPageDTO> deletedBoards(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getDeletedBoardPage(page, size));
        // 서비스에서 반환해주는 BoardPageDTO리스트를 여기서 반환함.
    }
    
    
    @GetMapping("/comments/deleted")
    public ResponseEntity<?> deletedComments(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getDeletedCommentPage(page, size));
    }
    
    
 // 허용하는 행위 종류 (ADMIN_LOG 체크 제약과 맞춤)
    private static final Set<String> ALLOWED_ACTIONS = Set.of(
            "BOARD_DELETE", "COMMENT_DELETE", "MEMBER_ROLE_CHANGE",
            "CATEGORY_CREATE", "CATEGORY_UPDATE", "CATEGORY_DELETE");
    //Admin로그에서 기록할 수 있는 작업 종류 6가지를 못박아두는 용도, 이 외의 용도가 삽입되지 못하게끔

    
    
    // 목록: actionType이 없으면 전체, 있으면 해당 종류만
    @GetMapping("/logs")
    public ResponseEntity<?> adminLogs(
            @RequestParam(value = "actionType", defaultValue = "") String actionType,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {

    	//비어있진 않은데, 위의 ALLOWED_ACTIONS안에 들어가있지 않으면 (6개 이외 다른거 존재시)
        if (!actionType.isEmpty() && !ALLOWED_ACTIONS.contains(actionType)) {
            return ResponseEntity.badRequest().body("잘못된 행위 종류입니다.");
            //실행 반려
        }

        //빈 DTO 생성
        AdminLogSearchDTO search = new AdminLogSearchDTO();
        //값 넣기
        search.setActionType(actionType);
        search.setPage(page);
        search.setSize(size);

        //값 넣은 DTO로 검색 후 결과를 리턴
        return ResponseEntity.ok(adminService.getAdminLogPage(search));
    }

    
    // 상세: 목록 행 클릭 시 모달에서 호출
    @GetMapping("/logs/{logId}")
    //이곳에선 삭제 사유, 삭제 시간 등을 표시하기 위한 모달창의 데이터
    public ResponseEntity<?> adminLogDetail(@PathVariable("logId") int logId) {
        try {
            AdminLogDTO log = adminService.getAdminLog(logId);
            return ResponseEntity.ok(log);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    
    // 추가 : 카테고리 생성
    @PostMapping("/categories/create")
    public ResponseEntity<?> createCategory(@RequestBody Map<String, String> body) {
        try {
            categoryService.createCategory(body.get("categoryName"));
            return ResponseEntity.ok("success");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // 추가 : 카테고리 삭제
    @DeleteMapping("/categories/delete/{categoryId}")
    public ResponseEntity<?> deleteCategory(@PathVariable("categoryId") int categoryId,
                                            @RequestBody(required = false) Map<String, String> body,
                                            HttpSession session) {
    						//매개변수 설명 : 삭제할 카테고리의 id / 삭제 사유 / 세션에 저장된 정보
    	
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        //로그인한 멤버 가져오기
        
        String reason = (body == null) ? null : body.get("reason");
        //사유 가져오기, 없어도 상관없음 (선택사항)
        
        try {
        	//카테고리 삭제 시도
            categoryService.deleteCategory(categoryId, loginUser, reason);
            
            //성공시 반환
            return ResponseEntity.ok("success");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @Autowired
    private MemberService memberService;

    // 회원 상세 (관리자: 아이디, 타임아웃 포함 전체)
    @GetMapping("/members/{memberId}")
    public ResponseEntity<?> memberInfo(@PathVariable("memberId") int memberId) {
        try {
            return ResponseEntity.ok(memberService.getMemberInfo(memberId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // 역할 변경 (승급/강등)
    @PutMapping("/members/{memberId}/role")
    public ResponseEntity<?> changeRole(@PathVariable("memberId") int memberId,
                                        @RequestBody Map<String, String> body,
                                        HttpSession session) {
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        try {
            adminService.changeMemberRole(memberId, loginUser, body.get("role"));
            return ResponseEntity.ok("success");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    //PutMapping은 이미 존재하는 데이터를 변경하는 매핑이래요
    // 타임아웃 적용 / 해제 (days 없으면 해제)
    @PutMapping("/members/{memberId}/timeout")
    public ResponseEntity<?> changeTimeout(@PathVariable("memberId") int memberId,
                                           @RequestBody Map<String, Object> body,
                                           HttpSession session) {
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        Integer days = body.get("days") == null ? null : ((Number) body.get("days")).intValue();
        String reason = (String) body.get("reason");
        try {
            adminService.changeTimeout(memberId, loginUser, days, reason);
            return ResponseEntity.ok("success");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    
    @GetMapping("/members/withdraw-requests")
    public ResponseEntity<?> withdrawRequests(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(adminService.getWithdrawRequests(page, size));
    }

    @PostMapping("/members/{memberId}/withdraw-approve")
    public ResponseEntity<?> approveWithdraw(@PathVariable("memberId") int memberId, HttpSession session) {
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        try {
            adminService.approveWithdraw(memberId, loginUser);
            return ResponseEntity.ok("success");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
}
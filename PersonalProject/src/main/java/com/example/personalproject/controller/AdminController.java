package com.example.personalproject.controller;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.personalproject.dto.AdminLogDTO;
import com.example.personalproject.dto.AdminLogSearchDTO;
import com.example.personalproject.dto.BoardPageDTO;
import com.example.personalproject.service.AdminService;
import com.example.personalproject.service.BoardService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private BoardService boardService;
    
    @Autowired
    private AdminService adminService;

    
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
    
    
    
}
package com.example.personalproject.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.personalproject.dto.CommentDTO;
import com.example.personalproject.dto.MemberDTO;
import com.example.personalproject.service.CommentService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/board")
public class CommentController {

    @Autowired
    private CommentService commentService;

    // 목록 조회: 비로그인도 가능
    @GetMapping("/{boardId}/comments")
    public ResponseEntity<List<CommentDTO>> list(@PathVariable("boardId") int boardId) {
    	//게시글 상세 클릭시 자동으로 불러올 GET요청
    	
        return ResponseEntity.ok(commentService.getComments(boardId));
        //getComments메서드는 현재 게시글Id를 인수로 받아 이 게시글에 존재하는 모든 댓글을 리스트로 가져옴.
    }

    
    // 등록: 로그인 필수, parentId가 있으면 답글
    @PostMapping("/{boardId}/comments")
    public ResponseEntity<?> write(@PathVariable("boardId") int boardId,
                                   @RequestBody CommentDTO body,
                                   HttpSession session) {  // 댓글 작성할때 프론트에서 받아올 데이터는 boardId와, 댓글 내용, 부모 ID를 CommentDTO에
    	
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        //현재 로그인 유저 확인 (백엔드에서도 확인해야함)
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        
        
        if (body.getCommentContent() == null || body.getCommentContent().isBlank()) {
        	// 내용이 없는 상태로 왔을 경우
            return ResponseEntity.badRequest().body("내용을 입력해 주세요.");
        }
        
        //현재 URL의 값중 boardId를 가져왔음, 등록할 댓글의 DTO엔 적용되어있지 않으므로 여기서 적용
        body.setBoardId(boardId);
        body.setMemberId(loginUser.getMemberId());   // 작성자는 세션 데이터로 적용
        try {
            commentService.writeComment(body); //댓글 작성 처리
            return ResponseEntity.ok("success");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    
    // 삭제: 작성자 + 어드민만 가능(소프트 삭제)
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<?> delete(@PathVariable("commentId") int commentId,
                                    @RequestBody(required = false) Map<String, String> body,
                                    HttpSession session) {
    	//똑같이 백엔드에서도 권환 확인
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        
        //사유 가져오기 : 삼항연산자를 사용해서
        String reason = (body == null) ? null : body.get("reason");
        try {
            commentService.deleteComment(commentId, loginUser, reason);
            //수정됨 : 삭제 사유에 해당하는 reason 추가
            return ResponseEntity.ok("success");
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
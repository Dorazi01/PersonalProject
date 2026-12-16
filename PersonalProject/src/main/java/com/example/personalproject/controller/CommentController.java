package com.example.personalproject.controller;

import java.util.List;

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
        return ResponseEntity.ok(commentService.getComments(boardId));
    }

    // 등록: 로그인 필수, parentId가 있으면 답글
    @PostMapping("/{boardId}/comments")
    public ResponseEntity<?> write(@PathVariable("boardId") int boardId,
                                   @RequestBody CommentDTO body,
                                   HttpSession session) {
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        if (body.getCommentContent() == null || body.getCommentContent().isBlank()) {
            return ResponseEntity.badRequest().body("내용을 입력해 주세요.");
        }

        body.setBoardId(boardId);
        body.setMemberId(loginUser.getMemberId());   // 작성자는 세션에서
        try {
            commentService.writeComment(body);
            return ResponseEntity.ok("success");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 삭제: 작성자 본인만 가능 (소프트 삭제)
    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<?> delete(@PathVariable("commentId") int commentId,
                                    HttpSession session) {
        MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
        if (loginUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
        }
        try {
            commentService.deleteComment(commentId, loginUser.getMemberId());
            return ResponseEntity.ok("success");
        } catch (SecurityException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
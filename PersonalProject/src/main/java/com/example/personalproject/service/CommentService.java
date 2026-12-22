package com.example.personalproject.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.personalproject.dto.CommentDTO;
import com.example.personalproject.dto.MemberDTO;
import com.example.personalproject.mapper.AdminMapper;
import com.example.personalproject.mapper.CommentMapper;

@Service
public class CommentService {

    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private AdminMapper adminMapper;

    public List<CommentDTO> getComments(int boardId) {
        return commentMapper.selectCommentsByBoard(boardId);
    }

    @Transactional
    public void writeComment(CommentDTO comment) {
        // 답글이면 부모가 최상위 댓글인지 검사 (답글에 답글 금지)
        if (comment.getParentId() != null) { //부모 댓글이 있을 경우
            CommentDTO parent = commentMapper.selectCommentById(comment.getParentId());
            //현재 작성하려는 댓글 데이터의 부모 댓글이 있는지 확인
            
            if (parent == null) {    //답글 작성중 원댓글이 삭제되거나, 
                throw new IllegalArgumentException("원댓글이 존재하지 않습니다.");
            }
            if (parent.getParentId() != null) { // 부모댓글의 부모 Id가 있을 경우(답글의 답글)
                throw new IllegalArgumentException("답글에는 답글을 달 수 없습니다.");
            }
            
            
            if (parent.getBoardId() != comment.getBoardId()) { //부모 댓글과 현재 댓글이 가리키는 게시글 번호가 다를 때
                throw new IllegalArgumentException("잘못된 요청입니다.");
            }
            
            
        }
        
        commentMapper.insertComment(comment);
        //댓글 작성
    }

    
    //댓글 삭제 기능 / 추가 : 운영자 일 경우 삭제 사유 작성
    @Transactional
    public void deleteComment(int commentId, MemberDTO requester, String reason) {
    	//멤버변수 나열 / 1.삭제하려는 댓글id, 요청자, 삭제 사유 문자열
    	
    	//삭제하려는 댓글id로 댓글의 정보 가져오기
        CommentDTO target = commentMapper.selectCommentById(commentId);
        
        //예외처리
        if (target == null) {
            throw new IllegalArgumentException("존재하지 않는 댓글입니다.");
        }
        if ("Y".equals(target.getIsDeleted())) {
            throw new IllegalArgumentException("이미 삭제된 댓글입니다.");
        }
        
        
        //작성자이거나, 어드민일 경우 판단
        boolean isOwner = target.getMemberId() == requester.getMemberId();
        boolean isAdmin = "ADMIN".equals(requester.getMemberRole());
        
        
        if (!isOwner && !isAdmin) throw new SecurityException("삭제 권한이 없습니다.");
        if (!isOwner && (reason == null || reason.isBlank())) {
            throw new IllegalArgumentException("삭제 사유를 입력해 주세요.");
        }
        
        //작성자일 경우
        commentMapper.deleteComment(commentId);
        
        //어드민일 경우 삭제 로그 삽입
        if (!isOwner) {
            adminMapper.insertAdminLog(requester.getMemberId(), "COMMENT_DELETE", "COMMENT", commentId, reason, null);
        }
    }
}
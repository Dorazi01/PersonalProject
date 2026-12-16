package com.example.personalproject.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.personalproject.dto.CommentDTO;
import com.example.personalproject.mapper.CommentMapper;

@Service
public class CommentService {

    @Autowired
    private CommentMapper commentMapper;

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

    @Transactional
    public void deleteComment(int commentId, int memberId) {
    	
        CommentDTO target = commentMapper.selectCommentById(commentId);
        //삭제하려는 댓글이 보이지 않을때
        if (target == null) {
            throw new IllegalArgumentException("존재하지 않는 댓글입니다.");
        }
        //삭제하려는 사람이 작성한 사람이 아닐 때
        if (target.getMemberId() != memberId) {
            throw new SecurityException("삭제 권한이 없습니다.");
        }
        
        //댓글 삭제처리.
        commentMapper.deleteComment(commentId);
        
    }
}
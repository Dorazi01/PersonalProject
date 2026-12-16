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
        if (comment.getParentId() != null) {
            CommentDTO parent = commentMapper.selectCommentById(comment.getParentId());
            if (parent == null || parent.getParentId() != null) {
                throw new IllegalArgumentException("답글에는 답글을 달 수 없습니다.");
            }
            if (parent.getBoardId() != comment.getBoardId()) {
                throw new IllegalArgumentException("잘못된 요청입니다.");
            }
        }
        commentMapper.insertComment(comment);
    }

    @Transactional
    public void deleteComment(int commentId, int memberId) {
        CommentDTO target = commentMapper.selectCommentById(commentId);
        if (target == null) {
            throw new IllegalArgumentException("존재하지 않는 댓글입니다.");
        }
        if (target.getMemberId() != memberId) {
            throw new SecurityException("삭제 권한이 없습니다.");
        }
        commentMapper.deleteComment(commentId);
    }
}
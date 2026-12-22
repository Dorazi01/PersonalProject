package com.example.personalproject.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.personalproject.dto.CommentDTO;

@Mapper
public interface CommentMapper {

	List<CommentDTO> selectCommentsByBoard(@Param("boardId") int boardId);
	//게시글 내부에 있는 모든 댓글 가져오기

	CommentDTO selectCommentById(@Param("commentId") int commentId);
	//댓글 작성, 삭제시 답글일 경우 이곳에서 부모commentId를 찾기위해 메서드 생성

	int insertComment(CommentDTO comment);
	// 댓글 작성

	int deleteComment(@Param("commentId") int commentId);
	// 삭제시 isDeleted 를 Y 로 바꾸기만 할것 (본문 변경은 없음)
	// isDeleted가 Y일 경우 "삭제된 댓글입니다"로 출력되게 설정
	
	
	//댓글 로그 확인용
	int countDeletedComments();
	List<CommentDTO> selectDeletedComments(@Param("offset") int offset, @Param("size") int size);
	
}
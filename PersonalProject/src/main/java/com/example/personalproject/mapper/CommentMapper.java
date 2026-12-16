package com.example.personalproject.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.personalproject.dto.CommentDTO;

@Mapper
public interface CommentMapper {

    List<CommentDTO> selectCommentsByBoard(@Param("boardId") int boardId);

    CommentDTO selectCommentById(@Param("commentId") int commentId);

    int insertComment(CommentDTO comment);

    int deleteComment(@Param("commentId") int commentId);
}
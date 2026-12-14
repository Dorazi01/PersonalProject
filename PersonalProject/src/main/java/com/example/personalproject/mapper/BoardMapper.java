package com.example.personalproject.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.personalproject.dto.BoardDTO;
import com.example.personalproject.dto.BoardImageDTO;
import com.example.personalproject.dto.BoardSearchDTO;

@Mapper
public interface BoardMapper {
	
	
	
	BoardDTO selectBoardById(int boardId);
	
	
	int countRecentRecs(@Param("boardId") int boardId,
            			@Param("memberId") int memberId);

	int insertRecs(@Param("boardId") int boardId,
			       @Param("memberId") int memberId,
			       @Param("recsType") String recsType);
	
	Integer lockBoard(@Param("boardId") int boardId);
	
	void updateHit(@Param("boardId")int boardId);


	
	int insertBoard(BoardDTO board);
	
	int insertBoardImage(BoardImageDTO image);
	
	List<String> selectImagePaths(@Param("boardId") int boardId);
	
	List<BoardDTO> searchBoard(BoardSearchDTO search);

	int countSearchBoard(BoardSearchDTO search);
	


}

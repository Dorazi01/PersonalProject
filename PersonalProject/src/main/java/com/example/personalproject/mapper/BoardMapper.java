package com.example.personalproject.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.personalproject.dto.BoardDTO;
import com.example.personalproject.dto.BoardImageDTO;
import com.example.personalproject.dto.BoardSearchDTO;

@Mapper
public interface BoardMapper {
	
	List<BoardDTO> searchBoard(BoardSearchDTO search);
	//키워드, 페이지, 게시글 페이지당 표시 게시글 크기 당 가져올 게시글 리스트 가져오기 메서드
	
	BoardDTO selectBoardById(int boardId);
	//게시글 번호로 게시글 하나의 정보 가져오기
	
	int countRecentRecs(@Param("boardId") int boardId,
            			@Param("memberId") int memberId);
	//해당 멤버의 해당 게시글 번호 내부 추천 이력이 1일 내인지 확인

	int insertRecs(@Param("boardId") int boardId,
			       @Param("memberId") int memberId,
			       @Param("recsType") String recsType);
	//해당 게시글에, 해당 멤버가 추천/비추천 눌렀을때 처리
	
	Integer lockBoard(@Param("boardId") int boardId);
	// 동시 연속 추천을 막기 위해 직렬화하는것 : 
	
	void updateHit(@Param("boardId")int boardId);
	// 현재 게시글의 조회수 올리는 기능

	
	int insertBoard(BoardDTO board);
	// 게시글 내부 데이터로 게시글 작성
	
	int insertBoardImage(BoardImageDTO image);
	// 게시글 번호, 이미지 번호, 이미지순서, 이미지 경로 저장
	
	List<String> selectImagePaths(@Param("boardId") int boardId);
	// 게시글에 이미지 출력할 때 사용함
	

	int countSearchBoard(BoardSearchDTO search);
	// 검색 결과 N건 / 검색결과 없음 표시용
	
	void deleteBoard(@Param("boardId") int boardId);
	//게시글 번호를 인수로 받아 게시글 삭제
	
	List<BoardDTO> selectDeletedBoards(@Param("offset") int offset, @Param("size") int size);
	//삭제된 게시글만 따로 조회하는용

	int countDeletedBoards();
	//삭제된 게시글 갯수 확인용
	
	
	BoardDTO selectBoardForEdit(@Param("boardId") int boardId);
	// 게시글 수정용 게시글 가져오기
	
	int updateBoard(BoardDTO board);
	// 게시글 수정용

}

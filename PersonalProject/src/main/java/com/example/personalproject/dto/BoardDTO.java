package com.example.personalproject.dto;

import java.util.List;

import lombok.Data;

@Data
public class BoardDTO {
	int boardId;
	String boardTitle;
	String boardContent;
	String boardDate;
	int memberId;
	String isDeleted; //현재 게시글이 삭제되었는지
	//조인용 키 속성
	
	String memberNickname;
	int boardHit;
	int boardRecs;	
	int boardAntirecs;
	int categoryId;
	String categoryName;
	//Select 저장용 속성
	//스칼라 서브쿼리 사용
	
	List<String> imagePaths;   // 저장된 이미지 경로 목록 (응답용)
	
}

package com.example.personalproject.service;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.personalproject.dto.BoardDTO;
import com.example.personalproject.dto.BoardImageDTO;
import com.example.personalproject.dto.BoardPageDTO;
import com.example.personalproject.dto.BoardSearchDTO;
import com.example.personalproject.mapper.BoardMapper;

@Service
public class BoardService {

	@Autowired
	private BoardMapper boardMapper;
	@Autowired
	private FileStorageService fileStorageService;
	
	
	
	public BoardDTO getBoard(int boardId) {
	    BoardDTO board = boardMapper.selectBoardById(boardId);
	    if (board == null) {
	        return null;
	    }
	    board.setImagePaths(boardMapper.selectImagePaths(boardId));
	    return board;
	}
	
	@Transactional
	public void vote(int boardId, int memberId, String recsType) {
	    // 동시 요청 직렬화: 게시글 행 잠금
	    boardMapper.lockBoard(boardId);

	    int recent = boardMapper.countRecentRecs(boardId, memberId);
	    if (recent > 0) {
	        throw new IllegalStateException("24시간 이내에 이미 추천/비추천한 게시글입니다.");
	    }

	    boardMapper.insertRecs(boardId, memberId, recsType);
	}
	
	public void updateView(int boardId) {
		boardMapper.updateHit(boardId);
	}
	
	@Transactional(rollbackFor = Exception.class)
	public void writeBoard(BoardDTO board, List<MultipartFile> images) throws IOException {
	    boardMapper.insertBoard(board);   // selectKey로 board.boardId 채워짐

	    if (images == null) return;
	    int order = 0;
	    for (MultipartFile file : images) {
	        if (file.isEmpty()) continue;
	        String path = fileStorageService.save(file);   // UUID 파일명 저장 후 경로 반환
	        BoardImageDTO img = new BoardImageDTO();
	        img.setBoardId(board.getBoardId());
	        img.setImagePath(path);
	        img.setImageOrder(order++);
	        boardMapper.insertBoardImage(img);
	    }
	}
	
	

	public BoardPageDTO searchBoardPage(BoardSearchDTO search) {
	    if (search.getPage() < 1) search.setPage(1);
	    if (search.getSize() < 1) search.setSize(10);

	    BoardPageDTO result = new BoardPageDTO();
	    result.setBoards(boardMapper.searchBoard(search));
	    result.setTotalCount(boardMapper.countSearchBoard(search));
	    result.setPage(search.getPage());
	    result.setSize(search.getSize());
	    result.setTotalPages((int) Math.ceil((double) result.getTotalCount() / search.getSize()));
	    return result;
	}
	
}

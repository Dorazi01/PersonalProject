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
import com.example.personalproject.dto.MemberDTO;
import com.example.personalproject.mapper.AdminMapper;
import com.example.personalproject.mapper.BoardMapper;

@Service
public class BoardService {

	@Autowired
	private BoardMapper boardMapper;
	@Autowired
	private FileStorageService fileStorageService;
	@Autowired
	private AdminMapper adminMapper;
	
	
	// 게시글 상세보기 (매개변수로 게시글 번호)
	public BoardDTO getBoard(int boardId, MemberDTO requester) {
	    BoardDTO board = boardMapper.selectBoardById(boardId);
	    if (board == null) return null;
	    boolean isAdmin = requester != null && "ADMIN".equals(requester.getMemberRole());
	    
	    if ("Y".equals(board.getIsDeleted()) && !isAdmin) {
	        return null;   // 일반 사용자에게는 "없는 글"과 동일하게 처리
	    }
	    board.setImagePaths(boardMapper.selectImagePaths(boardId));
	    return board;
	}
	
	//트랜잭션 처리 : 처리하는도중엔 접근 불가능 + 처리하는 도중 오류 발생시 원복시킴
	@Transactional
	public void vote(int boardId, int memberId, String recsType) {
		//추천하려는 게시글 번호, 추천하는 회원번호, 추천/비추천 여부를 받음
		
	    // 동시 요청 직렬화: 게시글 행 잠금
		// 이유 : 연속으로 두번 눌렀을 때 동시 처리를 배제하기 위함
	    boardMapper.lockBoard(boardId);

	    //recent = 24시간 내에 이 사람이 이 게시글에 추천을 눌렀는지 확인
	    int recent = boardMapper.countRecentRecs(boardId, memberId);
	    if (recent > 0) {
	        throw new IllegalStateException("24시간 이내에 이미 추천/비추천한 게시글입니다.");
	    } //있으면 오류 발생하고 끝
	    
	    //없으면 추천기능 실행
	    boardMapper.insertRecs(boardId, memberId, recsType);
	}
	
	//GET호출로 조회수 증가
	public void updateView(int boardId) {
		boardMapper.updateHit(boardId);
	}
	
	
	//트랙잭션 처리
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
	
	
	
	
	
	//삭제 기능 추가
	//트랙잭션 선언
	@Transactional
	public void deleteBoard(int boardId, MemberDTO requester, String reason) {
		
		//게시글이 존재하는지부터 찾음
	    BoardDTO target = boardMapper.selectBoardById(boardId);
	    
	    
	    
	    if (target == null) {
	        throw new IllegalArgumentException("존재하지 않는 게시글입니다.");
	    }
	    
	    //이미 삭제된 게시글의 경우
	    if ("Y".equals(target.getIsDeleted())) {
	        throw new IllegalArgumentException("이미 삭제된 게시글입니다.");
	    }
	    
	    
	    
	    
	    boolean isOwner = target.getMemberId() == requester.getMemberId();
	    boolean isAdmin = "ADMIN".equals(requester.getMemberRole());
	    if (!isOwner && !isAdmin) throw new SecurityException("삭제 권한이 없습니다.");
	    if (!isOwner && (reason == null || reason.isBlank())) throw new IllegalArgumentException("삭제 사유를 입력해 주세요.");

	    boardMapper.deleteBoard(boardId);
	    if (!isOwner) {
	        adminMapper.insertAdminLog(requester.getMemberId(), "BOARD_DELETE", "BOARD", boardId, reason, null);
	    }
	}
	
	
	
	//게시글 수정 기능
	@Transactional
	public void updateBoard(int boardId, MemberDTO requester, String title, String content, int categoryId) {
		// 예외처리
	    if (title == null || title.isBlank()) throw new IllegalArgumentException("제목을 입력해 주세요.");
	    if (content == null || content.isBlank()) throw new IllegalArgumentException("내용을 입력해 주세요.");
	    if (categoryId <= 0) throw new IllegalArgumentException("카테고리를 선택해 주세요.");
	    
	    
	    // 수정할 게시글 원글의 예외처리
	    // 수정할 원본 글 가져옴
	    BoardDTO target = boardMapper.selectBoardForEdit(boardId);
	    if (target == null) throw new IllegalArgumentException("존재하지 않는 게시글입니다.");
	    if ("Y".equals(target.getIsDeleted())) throw new IllegalArgumentException("삭제된 게시글은 수정할 수 없습니다.");
	    if (target.getMemberId() != requester.getMemberId()) throw new SecurityException("수정 권한이 없습니다.");
	    
	    //수정 처리
	    BoardDTO board = new BoardDTO();
	    board.setBoardId(boardId);
	    board.setBoardTitle(title.trim());
	    board.setBoardContent(content);
	    board.setCategoryId(categoryId);
	    boardMapper.updateBoard(board);
	}
	
	
}

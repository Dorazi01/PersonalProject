package com.example.personalproject.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.personalproject.dto.BoardDTO;
import com.example.personalproject.dto.BoardPageDTO;
import com.example.personalproject.dto.BoardSearchDTO;
import com.example.personalproject.dto.CategoryDTO;
import com.example.personalproject.dto.MemberDTO;
import com.example.personalproject.service.BoardService;
import com.example.personalproject.service.CategoryService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/board")
public class BoardController {
	
	@Autowired
	private BoardService boardService;
	@Autowired
	private CategoryService categoryService;
	
	
	
	
	
	@GetMapping("/{boardId}")
	public ResponseEntity<?> boardDetail(@PathVariable("boardId") int boardId, HttpSession session) {
		
	    MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
	    
	    
	    
	    BoardDTO board = boardService.getBoard(boardId, loginUser);
	    
	    if (board == null) {
	        return ResponseEntity.notFound().build();
	    }
	    boardService.updateView(boardId);
	    return ResponseEntity.ok(board);
	}
	
	@PostMapping("/{boardId}/recs")
	public ResponseEntity<?> vote(@PathVariable("boardId") int boardId,
	                              @RequestBody Map<String, String> body,
	                              HttpSession session) {
	    MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
	    if (loginUser == null) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
	    }

	    String recsType = body.get("recsType");   // "추천" 또는 "비추천"
	    if (!"추천".equals(recsType) && !"비추천".equals(recsType)) {
	        return ResponseEntity.badRequest().body("잘못된 요청입니다.");
	    }

	    try {
	        boardService.vote(boardId, loginUser.getMemberId(), recsType);
	        return ResponseEntity.ok("success");
	    } catch (IllegalStateException e) {
	        return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
	    }
	}
	
	
		@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
		public ResponseEntity<?> write(@RequestParam("boardTitle") String boardTitle,
		                               @RequestParam("boardContent") String boardContent,
		                               @RequestParam("categoryId") int categoryId,
		                               @RequestParam(value = "images", required = false) List<MultipartFile> images,
		                               HttpSession session) {
	
		    MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
		    if (loginUser == null) {
		        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
		    }
	
		    if (categoryId <= 0) {
		        return ResponseEntity.badRequest().body("카테고리를 선택해 주세요.");
		    }
	
		    if (images != null && images.size() > 10) {
		        return ResponseEntity.badRequest().body("이미지는 최대 10장까지 첨부할 수 있습니다.");
		    }
	
		    BoardDTO board = new BoardDTO();
		    board.setBoardTitle(boardTitle);
		    board.setBoardContent(boardContent);
		    board.setCategoryId(categoryId);
		    board.setMemberId(loginUser.getMemberId());
	
		    try {
		        boardService.writeBoard(board, images);
		        return ResponseEntity.ok("success");
		    } catch (IOException e) {
		        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("이미지 저장에 실패했습니다.");
		    }
		}
		
		//게시글 검색을 위한 매핑
		@GetMapping("/search")
		public ResponseEntity<BoardPageDTO> boardSearch(
		        @RequestParam(value = "type", defaultValue = "제목+내용") String type,
		        @RequestParam(value = "keyword", defaultValue = "") String keyword,
		        @RequestParam(value = "page", defaultValue = "1") int page,
		        @RequestParam(value = "size", defaultValue = "10") int size,
		        @RequestParam(value = "categoryId", defaultValue = "0") int categoryId) {

		    BoardSearchDTO search = new BoardSearchDTO();
		    search.setType(type);
		    search.setKeyword(keyword.trim());
		    search.setPage(page);
		    search.setSize(size);
		    search.setCategoryId(categoryId);
		    return ResponseEntity.ok(boardService.searchBoardPage(search));
		}
	
		//게시글 삭제를 위한 매핑
		@DeleteMapping("/{boardId}")
		public ResponseEntity<?> deleteBoard(@PathVariable("boardId") int boardId, 
											 @RequestBody(required = false) Map<String, String> body, 
											 HttpSession session) {
			//가져오는 매개변수 : 게시글 번호, 세션에 저장되어있는 로그인한 멤버 정보 + 삭제 사유 (관리자가 삭제했을  경우에만)
			
			
			//로그인 유저 정보가 같은지 확인
		    MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
		    if (loginUser == null) {
		        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
		    }
		    
		    String reason = (body == null) ? null : body.get("reason");

		    try {
		        boardService.deleteBoard(boardId, loginUser, reason);
		        return ResponseEntity.ok("success");
		    } catch (SecurityException e) {
		        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
		    } catch (IllegalArgumentException e) {
		        return ResponseEntity.badRequest().body(e.getMessage());
		    }
		}
		
		//추가 : 카테고리 목록 조회
		@GetMapping("/categories")
		public ResponseEntity<List<CategoryDTO>> categories() {
		    return ResponseEntity.ok(categoryService.getCategories());
		}
		
		
		//추가 : 글 수정
		@PutMapping("/{boardId}")
		public ResponseEntity<?> updateBoard(@PathVariable("boardId") int boardId,
		                                     @RequestBody Map<String, Object> body,
		                                     HttpSession session) {
			//로그인된 유저 정보 가져오기
		    MemberDTO loginUser = (MemberDTO) session.getAttribute("loginUser");
		    if (loginUser == null) {
		        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("로그인이 필요합니다.");
		    }
		    //수정 처리 시도
		    try {
		        boardService.updateBoard(boardId, loginUser,
		                (String) body.get("boardTitle"),
		                (String) body.get("boardContent"),
		                ((Number) body.get("categoryId")).intValue());
		        return ResponseEntity.ok("success");
		        
		    } catch (SecurityException e) { //예외 캐치
		        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
		    } catch (IllegalArgumentException e) {
		        return ResponseEntity.badRequest().body(e.getMessage());
		    }
		}
}

package com.example.personalproject.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.personalproject.dto.BoardPageDTO;
import com.example.personalproject.service.BoardService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private BoardService boardService;

    // 인터셉터가 운영자 여부를 먼저 검사하므로 여기서는 비즈니스 로직만 둔다
    @GetMapping("/boards/deleted")
    public ResponseEntity<BoardPageDTO> deletedBoards(
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(boardService.getDeletedBoardPage(page, size));
    }
}
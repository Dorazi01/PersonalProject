package com.example.personalproject.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.personalproject.dto.AdminLogDTO;
import com.example.personalproject.dto.AdminLogPageDTO;
import com.example.personalproject.dto.AdminLogSearchDTO;
import com.example.personalproject.mapper.AdminMapper;


@Service
public class AdminService {

    @Autowired
    private AdminMapper adminMapper;

    
    //관리 로그 조회
    public AdminLogPageDTO getAdminLogPage(AdminLogSearchDTO search) {
    	//초깃값 설정 부분
        if (search.getPage() < 1) search.setPage(1);
        if (search.getSize() < 1) search.setSize(10);
        
        //가져온 검색 결과를 세팅하는 과정
        
        
        //빈 DTO 생성
        AdminLogPageDTO result = new AdminLogPageDTO();
        
        //빈 DTO에 검색 조건을 사용해 검색 결과 삽입
        result.setLogs(adminMapper.selectAdminLogs(search));
        result.setTotalCount(adminMapper.countAdminLogs(search));
        result.setPage(search.getPage());
        result.setSize(search.getSize());
        result.setTotalPages((int) Math.ceil((double) result.getTotalCount() / search.getSize()));
        
        
        //검색 결과 반환
        return result;
    }

    //로그 리스트에서 로그 클릭시 로그Id로 상세 모달창 불러오는 기능
    public AdminLogDTO getAdminLog(int logId) {
        AdminLogDTO log = adminMapper.selectAdminLogById(logId);
        if (log == null) {
            throw new IllegalArgumentException("존재하지 않는 로그입니다.");
        }
        return log;
    }
}
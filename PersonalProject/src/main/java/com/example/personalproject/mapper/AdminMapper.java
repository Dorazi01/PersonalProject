package com.example.personalproject.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.personalproject.dto.AdminLogDTO;
import com.example.personalproject.dto.AdminLogSearchDTO;
import com.example.personalproject.dto.MemberDTO;

//관리자가 사용할 SQL문
@Mapper
public interface AdminMapper {

    int insertAdminLog(@Param("adminId") int adminId,
                       @Param("actionType") String actionType,
                       @Param("targetType") String targetType,
                       @Param("targetId") int targetId,
                       @Param("reason") String reason,
                       @Param("detail") String detail);
    //이력 테이블 추가용
    
    List<AdminLogDTO> selectAdminLogs(AdminLogSearchDTO search);

    int countAdminLogs(AdminLogSearchDTO search);

    AdminLogDTO selectAdminLogById(@Param("logId") int logId);
    
 // AdminMapper
    int updateBlockedUntil(@Param("memberId") int memberId, @Param("days") Integer days);
    
    
    
    int updateMemberRole(@Param("memberId") int memberId, @Param("role") String role);
    
    
    List<MemberDTO> selectWithdrawRequests(@Param("offset") int offset, @Param("size") int size);
	// 회원 요청 페이지네이션

	int countWithdrawRequests();
	// 전체 회원 요청 조회 수
	
	int approveWithdraw(@Param("memberId") int memberId);
	// 탈퇴 요청 승인처리
	
	
	
	int insertWithdrawHistory(@Param("memberId") int memberId);
	// 탈퇴 요청 승인시 탈퇴하는 회원의 정보 이력 임시 저장
	
	
	
	
	
}
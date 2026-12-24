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
    
    
}
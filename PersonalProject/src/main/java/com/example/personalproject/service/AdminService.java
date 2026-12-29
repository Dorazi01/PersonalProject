package com.example.personalproject.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.personalproject.dto.AdminLogDTO;
import com.example.personalproject.dto.AdminLogPageDTO;
import com.example.personalproject.dto.AdminLogSearchDTO;
import com.example.personalproject.dto.BoardPageDTO;
import com.example.personalproject.dto.CommentPageDTO;
import com.example.personalproject.dto.MemberDTO;
import com.example.personalproject.mapper.AdminMapper;
import com.example.personalproject.mapper.BoardMapper;
import com.example.personalproject.mapper.CommentMapper;
import com.example.personalproject.mapper.MemberMapper;


@Service
public class AdminService {

    @Autowired
    private AdminMapper adminMapper;
    @Autowired
    private BoardMapper boardMapper;
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private MemberMapper memberMapper;

    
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
    
  //삭제된 게시글 리스트 가져오는 메서드 (BoardPageDTO에는 검색조건과 검색결과가 적용된 BoardDTO리스트가 들어있음)
  	public BoardPageDTO getDeletedBoardPage(int page, int size) {
  	    if (page < 1) page = 1;
  	    if (size < 1) size = 10;
  	    //오류 차단용 page size값 정상화

  	    int offset = (page - 1) * size;
  	    BoardPageDTO result = new BoardPageDTO();
  	    result.setBoards(boardMapper.selectDeletedBoards(offset, size));
  	    result.setTotalCount(boardMapper.countDeletedBoards());
  	    result.setPage(page);
  	    result.setSize(size);
  	    result.setTotalPages((int) Math.ceil((double) result.getTotalCount() / size));
  	    return result;
  	}
  	
  	
  //삭제된 댓글 리스트 가져오는 메서드 (CommentPageDTO에는 검색조건과 검색결과가 적용된 CommentDTO리스트가 들어있음)
  	public CommentPageDTO getDeletedCommentPage(int page, int size) {
  	    if (page < 1) page = 1;
  	    if (size < 1) size = 10;
  	    //오류 차단용 page size값 정상화

  	    int offset = (page - 1) * size;
  	    CommentPageDTO result = new CommentPageDTO();
  	    result.setComments(commentMapper.selectDeletedComments(offset, size));
  	    result.setTotalCount(commentMapper.countDeletedComments());
  	    result.setPage(page);
  	    result.setSize(size);
  	    result.setTotalPages((int) Math.ceil((double) result.getTotalCount() / size));
  	    return result;
  	}
  	
  	
 // 타임아웃 적용 / 해제 (days가 null이면 해제)
    @Transactional
    public void changeTimeout(int targetId, MemberDTO requester, Integer days, String reason) {
    	//가져오는 객체 : 타임아웃 목표, 요청자, 타임아웃 기간, 사유
    	
    	//예외처리들
        if (targetId == requester.getMemberId()) {
            throw new IllegalArgumentException("자기 자신은 타임아웃할 수 없습니다.");
        }
        MemberDTO target = memberMapper.selectMemberRoleById(targetId);
        if (target == null) {
            throw new IllegalArgumentException("존재하지 않는 회원입니다.");
        }
        if ("ADMIN".equals(target.getMemberRole())) {
            throw new IllegalArgumentException("운영자는 타임아웃할 수 없습니다.");
        }

        
        
        if (days == null) {
            // 해제
            adminMapper.updateBlockedUntil(targetId, null);
            adminMapper.insertAdminLog(requester.getMemberId(), "MEMBER_TIMEOUT_RELEASE", "MEMBER",
                    targetId, null, "타임아웃 해제");
        } else {
            // 적용: 사유 필수, 기간은 프리셋만 허용
            if (reason == null || reason.isBlank()) {
                throw new IllegalArgumentException("타임아웃 사유를 입력해 주세요.");
            }
            if (days != 1 && days != 7 && days != 30) {
                throw new IllegalArgumentException("잘못된 기간입니다.");
            }
            adminMapper.updateBlockedUntil(targetId, days);
            adminMapper.insertAdminLog(requester.getMemberId(), "MEMBER_TIMEOUT", "MEMBER",
                    targetId, reason.trim(), days + "일 타임아웃");
        }
    }

    // 역할 변경 (승급/강등)
    @Transactional
    public void changeMemberRole(int targetId, MemberDTO requester, String role) {
        if (!"USER".equals(role) && !"ADMIN".equals(role)) {
            throw new IllegalArgumentException("잘못된 권한 값입니다.");
        }
        if (targetId == requester.getMemberId()) {
            throw new IllegalArgumentException("자기 자신의 권한은 변경할 수 없습니다.");
        }

        MemberDTO target = memberMapper.selectMemberRoleById(targetId);
        if (target == null) {
            throw new IllegalArgumentException("존재하지 않는 회원입니다.");
        }
        if (role.equals(target.getMemberRole())) {
            throw new IllegalArgumentException("이미 같은 권한입니다.");
        }

        adminMapper.updateMemberRole(targetId, role);
        adminMapper.insertAdminLog(requester.getMemberId(), "MEMBER_ROLE_CHANGE", "MEMBER",
                targetId, null, target.getMemberRole() + " → " + role);
    }
  	
    public List<MemberDTO> getWithdrawRequests(int page, int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        return adminMapper.selectWithdrawRequests((page - 1) * size, size);
    }

    @Transactional
    public void approveWithdraw(int targetId, MemberDTO requester) {
        if (targetId == requester.getMemberId()) {
            throw new IllegalArgumentException("자기 자신의 탈퇴는 승인할 수 없습니다.");
        }
        // 1) 이력 저장 (개인 정보가 지워지기 전에 먼저)
        if (adminMapper.insertWithdrawHistory(targetId) == 0) {
            throw new IllegalArgumentException("탈퇴 요청 상태가 아니거나 존재하지 않는 회원입니다.");
        }
        // 2) 개인 정보 제거
        adminMapper.approveWithdraw(targetId);
        // 3) 운영 로그
        adminMapper.insertAdminLog(requester.getMemberId(), "MEMBER_WITHDRAW_APPROVE", "MEMBER",
                targetId, null, "탈퇴 승인, 개인 정보 삭제 (이력 60일 보관)");
    }
  	
  	
  	
}
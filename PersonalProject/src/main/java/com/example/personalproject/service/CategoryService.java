package com.example.personalproject.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.personalproject.dto.CategoryDTO;
import com.example.personalproject.dto.MemberDTO;
import com.example.personalproject.mapper.AdminMapper;
import com.example.personalproject.mapper.CategoryMapper;

@Service
public class CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private AdminMapper adminMapper;

    public List<CategoryDTO> getCategories() {
        return categoryMapper.selectCategories();
    }
    //전체 리스트만 받아서 반환만 하면 됨

    @Transactional
    public void createCategory(String categoryName) {
    	//오류 처리
        if (categoryName == null || categoryName.isBlank()) { //이름이 비어있을 때
            throw new IllegalArgumentException("카테고리 이름을 입력해 주세요.");
        }
        String name = categoryName.trim();
        if (name.length() > 20) { //20자 이상일 때
            throw new IllegalArgumentException("카테고리 이름은 20자 이하여야 합니다.");
        }
        if (categoryMapper.countCategoryByName(name) > 0) { //중복 카테고리 존재시
            throw new IllegalArgumentException("이미 존재하는 카테고리입니다.");
        }
        
        
        
        CategoryDTO category = new CategoryDTO();
        //빈 객체 생성
        
        category.setCategoryName(name);
        //이름만 지정
        
        categoryMapper.insertCategory(category);
        //카테고리 테이블에 삽입
    }
    
    
    
    //카테고리 삭제 처리 / 원본 카테고리 Id를 알아와서, 그 카테고리로 적용된 모든 글을 일반으로 바꾼 후에, 카테고리를 삭제하기
    @Transactional
    public void deleteCategory(int categoryId, MemberDTO requester, String reason) {
    	
        CategoryDTO target = categoryMapper.selectCategoryById(categoryId);
        //매개변수로 가져온 카테고리 번호로 카테고리 한 개의 정보를 찾기
        
        if (target == null) {
            throw new IllegalArgumentException("존재하지 않는 카테고리입니다.");
        }
        if ("Y".equals(target.getIsDefault())) {
            throw new IllegalArgumentException("기본 카테고리는 삭제할 수 없습니다.");
        }
        //예외처리
        
        
        // 사유는 선택 사항: 비어 있으면 null로 저장
        String safeReason = (reason == null || reason.isBlank()) ? null : reason.trim();


        int defaultId = categoryMapper.selectDefaultCategoryId();
        //기본 id 찾기 : 1
        
        int moved = categoryMapper.moveBoardsToDefault(categoryId, defaultId);
        // int 변수인 이유 : SQL매퍼의 <update> 이기 때문에 자동으로 변경된 int 결과 행이 반환됨 
        // 현재 삭제할 카테고리의 모든 글을 기본으로 옮기고
        
        categoryMapper.deleteCategory(categoryId);
        // delete도 int 결과가 반환되지만, 받지 않을 수도 있음.
        // 삭제
        	
        adminMapper.insertAdminLog(requester.getMemberId(), "CATEGORY_DELETE", "CATEGORY",
                categoryId, reason, "이동된 글 " + moved + "건 → 기본 카테고리");
        // 삭제 성공 후 어드민 로그에 작성함.
    }
    
}
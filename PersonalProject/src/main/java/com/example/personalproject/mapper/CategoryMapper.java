package com.example.personalproject.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.personalproject.dto.CategoryDTO;

@Mapper
public interface CategoryMapper {

	
	List<CategoryDTO> selectCategories();
	//말머리 전부 가져오기
	
    int countCategoryByName(@Param("categoryName") String categoryName);
    //중복 카테고리가 존재하는지 확인하기
    
    int insertCategory(CategoryDTO category);
	//카테고리 추가
	
    
    CategoryDTO selectCategoryById(@Param("categoryId") int categoryId);
    //카테고리 Id로 한개의 정보 가져오기

    int countCategoryUsage(@Param("categoryId") int categoryId);
    // 중복 카테고리 존재하는지 확인?

    int moveBoardsToDefault(@Param("fromCategoryId") int fromCategoryId,
                            @Param("toCategoryId") int toCategoryId);
    // 카테고리 삭제시 알아서 일반으로 이동

    int selectDefaultCategoryId();
    // 기본 카테고리의 Id 가져오기

    int deleteCategory(@Param("categoryId") int categoryId);
	// 기존 카테고리 삭제
    
    
}

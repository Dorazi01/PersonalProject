package com.example.personalproject.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.example.personalproject.interceptor.AdminInterceptor;
import com.example.personalproject.interceptor.WriteBlockInterceptor;

// @Congiguration 어노테이션은 스프링의 설정 파일임을 명시하고, 실행하자마자 바로 생성됨
@Configuration
public class WebConfig implements WebMvcConfigurer {

	//application.properties에 적어둔 파일 저장 경로 값을 가져옴
    @Value("${file.upload-dir}")
    private String uploadDir;

    @Autowired
    private AdminInterceptor adminInterceptor;
    
    @Autowired
    private WriteBlockInterceptor writeBlockInterceptor;
    
    
    //게시글에 첨부된 이미지나 다운로드 할 파일을 불러올때 사용함
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/upload/board/**")
                .addResourceLocations("file:///" + uploadDir + "/");
    }

    
    //특정 URL (/api/admin/)으로 시작되는 모든 요청은 여기서 채감
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/api/admin/**");
        
        registry.addInterceptor(writeBlockInterceptor)
        .addPathPatterns("/api/board", "/api/board/*/comments");
    }
    
    
    
    
}
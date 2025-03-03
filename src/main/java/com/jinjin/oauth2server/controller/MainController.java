package com.jinjin.oauth2server.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jinjin.oauth2server.dto.UserJoinDto;

import lombok.AllArgsConstructor;

// 회원 등록 요청을 처리하는 컨트롤러 클래스
@AllArgsConstructor
@RestController

public class MainController {


    // 회원 등록 처리 Form login
    @GetMapping("/")
    public String oAuth2Main(UserJoinDto registerDTO) {
        
        // 결과를 HTTP 상태 코드 200과 함께 반환.
        return "인증 서버에 로그인 되었습니다.";
    }
}


package com.jinjin.oauth2server.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.jinjin.oauth2server.dto.UserJoinDto;
import com.jinjin.oauth2server.service.JoinService;

import lombok.AllArgsConstructor;

// 회원 등록 요청을 처리하는 컨트롤러 클래스
@AllArgsConstructor
@Controller

public class UserJoinController {

    // 회원 등록을 처리하는 서비스
    private JoinService joinService;

    // 회원 등록 처리 Form login
    @GetMapping("/join")
    public String formLogin(UserJoinDto registerDTO) {
        
        // 결과를 HTTP 상태 코드 200과 함께 반환.
        return "joinPage";
    }
    // 회원 등록 처리 Form login
    @PostMapping("/join")
    @ResponseBody
    public ResponseEntity<Map<String, Object>>  formJoinProcess(UserJoinDto registerDTO) {
        
        Map<String, Object> result = joinService.joinProcess(registerDTO);
        return ResponseEntity.ok(result);
    }
}

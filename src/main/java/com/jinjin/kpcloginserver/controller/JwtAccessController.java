package com.jinjin.kpcloginserver.controller;


import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jinjin.kpcloginserver.common.jwt.service.DeleteJwtAccess;
import com.jinjin.kpcloginserver.common.jwt.service.GetJwtAccess;
import com.jinjin.kpcloginserver.common.jwt.service.InsertJwtAccess;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/jwt")
public class JwtAccessController {

    private final InsertJwtAccess insertJwtAccess;
    private final DeleteJwtAccess deleteJwtAccess;
    private final GetJwtAccess getJwtAccess;

    private static final Logger logger = LoggerFactory.getLogger(JwtAccessController.class);

    // 생성자를 통해 의존성 주입
    public JwtAccessController(InsertJwtAccess insertJwtAccess, DeleteJwtAccess deleteJwtAccess, GetJwtAccess getJwtAccess) {
        this.insertJwtAccess = insertJwtAccess;
        this.deleteJwtAccess = deleteJwtAccess;
        this.getJwtAccess = getJwtAccess;
    }
    @PostMapping("/check-login")
    public ResponseEntity<?> checkJwtValid(@RequestBody Map<String, Object> requestBody, HttpServletRequest request) {
        // 서비스 계층에서 구성된 ResponseEntity를 그대로 반환
        return insertJwtAccess.checkRefreshExists(requestBody, request);
    }

    // 사용자 id로 새로운 토큰 레코드 생성(프로젝트 이동을 위해)
    @PostMapping("/insert-access")
    public ResponseEntity<?> insertJwtAccess(
        @RequestBody Map<String, Object> requestBody, 
        HttpServletRequest request
    ) {
        // 서비스 계층에서 구성된 ResponseEntity를 그대로 반환
        return insertJwtAccess.insertJwtAccess(requestBody, request);
    }

    // 사용자 id로 토큰 조회
    @PostMapping("/get-access")
    public ResponseEntity<?> getAccessToken(
        @RequestBody Map<String, Object> requestBody, 
        HttpServletRequest request
    ) {
        // 서비스 계층에서 구성된 ResponseEntity를 그대로 반환
        return getJwtAccess.getJwtAccess(requestBody, request);
    }

    // 사용자 id로 토큰 삭제
    @PostMapping("/delete-access")
    public ResponseEntity<?> deleteTokens(
        @RequestBody Map<String, Object> requestBody, 
        HttpServletRequest request
    ) {
        // 서비스 계층에서 구성된 ResponseEntity를 그대로 반환
        return deleteJwtAccess.deleteJwtAccess(requestBody, request);
    }
}

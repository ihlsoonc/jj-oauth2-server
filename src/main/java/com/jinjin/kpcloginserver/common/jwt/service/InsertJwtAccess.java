package com.jinjin.kpcloginserver.common.jwt.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.jinjin.kpcloginserver.kpcloginserverApplication;
import com.jinjin.kpcloginserver.common.error.dto.ErrorResponse;
import com.jinjin.kpcloginserver.common.jwt.JwtProperties;
import com.jinjin.kpcloginserver.common.jwt.entity.AccessEntity;
import com.jinjin.kpcloginserver.common.jwt.repository.AccessRepository;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class InsertJwtAccess {

    private final JWTUtil jwtUtil;

    private static final Logger logger = LoggerFactory.getLogger(kpcloginserverApplication.class);
    private final AccessRepository accessRepository;

    public InsertJwtAccess(
        JWTUtil jwtUtil,
        AccessRepository accessRepository,
        JwtProperties jwtProperties
    ) {
        this.jwtUtil = jwtUtil;
        this.accessRepository = accessRepository;
    }

    public ResponseEntity<Map<String, Object>> checkRefreshExists(Map<String, Object> requestBody, HttpServletRequest request) {
    
        // Authorization 헤더에서 JWT 토큰 추출
        String refreshToken = jwtUtil.getRefreshTokenFromCookies(request, "Refresh");
        if ( refreshToken == null) {        //jwtFilter를 거치므로 null만 check
            ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "INVALID_HEADER ",
                "No refresh. in header"
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse.toMap());
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User is loggedin.");
        return ResponseEntity.ok(response);
    }

    public ResponseEntity<Map<String, Object>> insertJwtAccess(Map<String, Object> requestBody, HttpServletRequest request) {
    
        // Authorization 헤더에서 JWT 토큰 추출
        String authToken = jwtUtil.getAccessTokenFromHeader(request);
        String refreshToken = jwtUtil.getRefreshTokenFromCookies(request, "Refresh");
        if (authToken == null || refreshToken == null) {        //jwtFilter를 거치므로 null만 check
            ErrorResponse errorResponse = new ErrorResponse(
                HttpStatus.UNAUTHORIZED.value(),
                "INVALID_HEADER ",
                "No Authorization or refresh."
            );
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse.toMap());
        }

        //이미 있는 정보가 있다면 삭제
        String userid = (String) requestBody.get("userid"); // 사용자 id(uuid)
        accessRepository.deleteByuserid(userid);
        
        //추출한 토큰 정보 기록
        Date accessExpirationDate = new Date(System.currentTimeMillis());   //필요한 경우 추가 처리
        Date refreshExpirationDate = new Date(System.currentTimeMillis());  //필요한 경우 추가 처리
        String username = jwtUtil.getUsername(authToken);
        AccessEntity accessEntity = new AccessEntity();
        accessEntity.setUserid(userid);
        accessEntity.setUsername(username);
        accessEntity.setAccess(authToken);
        accessEntity.setAccess_expiration(accessExpirationDate);
        accessEntity.setRefresh(refreshToken);
        accessEntity.setRefresh_expiration(refreshExpirationDate);
        accessRepository.save(accessEntity);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "성공적으로 수행되었습니다.");
        return ResponseEntity.ok(response);
    }
}

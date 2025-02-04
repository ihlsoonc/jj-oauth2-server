package com.jinjin.kpcausserver.common.jwt.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.jinjin.kpcausserver.common.error.dto.ErrorResponse;
import com.jinjin.kpcausserver.common.jwt.entity.AccessEntity;
import com.jinjin.kpcausserver.common.jwt.repository.AccessRepository;
import com.jinjin.kpcausserver.user.entity.UserEntity;
import com.jinjin.kpcausserver.user.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
@Service
public class InsertJwtAccess {

    private final JWTUtil jwtUtil;
    private final AccessRepository accessRepository;
    private final UserRepository userRepository;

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
        String userid = (String) requestBody.get("userid"); // 사용자 id

        UserEntity userData = userRepository.findByuserid(userid);
        accessRepository.deleteByuserid(userid);
        
        //추출한 토큰 정보 기록
        Date accessExpirationDate = new Date(System.currentTimeMillis());   //필요한 경우 추가 처리
        Date refreshExpirationDate = new Date(System.currentTimeMillis());  //필요한 경우 추가 처리
        AccessEntity accessEntity = new AccessEntity();
        accessEntity.setUserid(userid);
        accessEntity.setUser_uuid(userData.getId());
        accessEntity.setUsername(userData.getUsername());
        accessEntity.setAccess(authToken);
        accessEntity.setAccess_expiration(accessExpirationDate);
        accessEntity.setRefresh(refreshToken);
        accessEntity.setRefresh_expiration(refreshExpirationDate);
        accessRepository.save(accessEntity);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "성공적으로 수행되었습니다.");
        response.put("userUUID", userData.getId());
        return ResponseEntity.ok(response);
    }
}

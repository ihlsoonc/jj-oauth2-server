
package com.jinjin.kpcloginserver.common.jwt.service;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.jinjin.kpcloginserver.common.error.dto.ErrorResponse;
import com.jinjin.kpcloginserver.common.filter.CustomLogoutFilter;
import com.jinjin.kpcloginserver.common.jwt.entity.AccessEntity;
import com.jinjin.kpcloginserver.common.jwt.repository.AccessRepository;

import jakarta.servlet.http.HttpServletRequest;


@Service
public class GetJwtAccess {

    private final AccessRepository accessRepository;
    private final JWTUtil jwtUtil;
    private static final Logger logger = LoggerFactory.getLogger(CustomLogoutFilter.class);

    public GetJwtAccess(AccessRepository accessRepository,JWTUtil jwtUtil) {
        this.accessRepository = accessRepository;
        this.jwtUtil = jwtUtil;
        }

        public ResponseEntity<Map<String, Object>> getJwtAccess(@RequestBody Map<String, Object> requestBody, HttpServletRequest request) {
            String userid = (String) requestBody.get("userid");
            AccessEntity tokenInfo  = accessRepository.findByuserid(userid);
            accessRepository.deleteByuserid(userid);        //조회 삭제
            Map<String, Object> response = new HashMap<>();
            if (tokenInfo != null) {
                String authToken = tokenInfo.getAccess();
                String roleFromToken =jwtUtil.getRole(authToken);
                response.put("userid", tokenInfo.getUserid());
                response.put("username", tokenInfo.getUsername());
                response.put("accessToken", authToken);
                response.put("refreshToken", tokenInfo.getRefresh());
                response.put("role", roleFromToken);
                return ResponseEntity.ok(response);
            } else {
                logger.error("\n\n------ {} : {}","ACCESS_NOTFOUND","Access token is not in DB. Please login.");
                Map<String, Object>  errorResponse = new ErrorResponse(401,"ACCESS_NOTFOUND", "권한이 없습니다. 다시 로그인해주세요.").toMap();
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
        }
  
}


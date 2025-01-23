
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
public class DeleteJwtAccess {

    private final AccessRepository accessRepository;
    private static final Logger logger = LoggerFactory.getLogger(CustomLogoutFilter.class);

    public DeleteJwtAccess(AccessRepository accessRepository) {
        this.accessRepository = accessRepository;
        }

        public ResponseEntity<Map<String, Object>> deleteJwtAccess(@RequestBody Map<String, Object> requestBody, HttpServletRequest request) {
            String userid = (String) requestBody.get("userid");
            AccessEntity tokenInfo  = accessRepository.findByuserid(userid);
            accessRepository.deleteByuserid(userid);        //조회후 삭제
            Map<String, Object> response = new HashMap<>();
            if (tokenInfo != null) {
                response.put("userid", tokenInfo.getUserid());
                response.put("message", "성공적으로 삭제되었습니다.");
                return ResponseEntity.ok(response);
            } else {
                logger.error("\n\n------ {} : {}","ACCESS_NOTFOUND","Access token is not in DB. Delete Failed ");
                Map<String, Object>  errorResponse = new ErrorResponse(401,"ACCESS_NOTFOUND", "서버 오류. 다시로그인해주세요.").toMap();
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
            }
        }
  
}


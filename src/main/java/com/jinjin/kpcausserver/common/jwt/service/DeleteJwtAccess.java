
package com.jinjin.kpcausserver.common.jwt.service;
import java.util.HashMap;
import java.util.Map;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import com.jinjin.kpcausserver.common.error.dto.ErrorResponse;
import com.jinjin.kpcausserver.common.jwt.entity.AccessEntity;
import com.jinjin.kpcausserver.common.jwt.repository.AccessRepository;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
@Service
public class DeleteJwtAccess {

    private final AccessRepository accessRepository;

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
            log.error("\n\n------ {} : {}","ACCESS_NOTFOUND","Access token is not in DB. Delete Failed ");
            Map<String, Object>  errorResponse = new ErrorResponse(401,"ACCESS_NOTFOUND", "서버 오류. 다시로그인해주세요.").toMap();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
        }
    }
  
}


package com.jinjin.kpcausserver.user.controller;
import com.jinjin.kpcausserver.user.service.UserService;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UserController {
@Autowired
    private UserService userService;

    // 사용자 정보 조회 (query로 조회 : query값과 queryType(telno, userid, email)을 파라메터로 함)
    @PostMapping("/getinfo-byquery")
    public ResponseEntity<Map<String, Object>> getUserByQuery(@RequestBody HashMap<String, Object> requestBody) {
        Map<String, Object> result = userService.getUserByQuery(requestBody); 
        return ResponseEntity.ok(result); 
    }

     
    // 사용자 정보 조회 (query로 조회는 동일하나 password verification이 있음)
    @PostMapping("/getinfo-byquery-and-password")
    public ResponseEntity<Map<String, Object>> getUserByQueryAndPassword(@RequestBody HashMap<String, Object> requestBody) {
        Map<String, Object> result = userService.getUserByQueryAndPassword(requestBody); 
        return ResponseEntity.ok(result); 
    }

    // 중복확인을 위한 email count
    @PostMapping("/get-email-count")
    public ResponseEntity<Map<String, Object>> getEmailCount(@RequestBody HashMap<String, Object> requestBody) {
        Map<String, Object> result = userService.getEmailCount(requestBody); 
        return ResponseEntity.ok(result); 
    }

    // 중복확인을 위한 telno count
    @PostMapping("/get-telno-count")
    public ResponseEntity<Map<String, Object>> getTelnoCount(@RequestBody HashMap<String, Object> requestBody) {
        Map<String, Object> result = userService.getTelnoCount(requestBody); 
        return ResponseEntity.ok(result); 
    }

    // 사용자 정보 수정
    @PostMapping("/update")
    public ResponseEntity<Map<String, Object>> updateUser(@RequestBody Map<String, Object> requestBody) {
        Map<String, Object> result = userService.updateUser(requestBody); // 서비스에서 사용자 정보 수정 처리
        return ResponseEntity.ok(result); 
    }

    // 비밀번호 변경
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(@RequestBody Map<String, Object> requestBody) {
        Map<String, Object> result = userService.changePassword(requestBody); // 서비스에서 비밀번호 변경 처리
        return ResponseEntity.ok(result); 
    }
}

package com.jinjin.kpcloginserver.common.sms.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jinjin.kpcloginserver.common.sms.service.SmsService;

import java.util.Map;

@RestController
@RequestMapping("/api/sendsms")
public class SmsController {
@Autowired
    private SmsService smsService;
    
    // 인증 코드 전송
    @PostMapping("/send-auth-code")
    public ResponseEntity<Map<String, Object>> sendVerificationMessage(@RequestBody Map<String, Object> requestBody) { 
        Map<String, Object> results = smsService.sendVerificationMessage(requestBody);
        return ResponseEntity.ok(results); 
    }
    // 인증 코드 검증
    @PostMapping("/verify-code")
    public ResponseEntity<Map<String, Object>> verifyCode(@RequestBody Map<String, Object> requestBody) {
        Map<String, Object> results = smsService.verifyCode(requestBody);
        return ResponseEntity.ok(results); 
    }
}

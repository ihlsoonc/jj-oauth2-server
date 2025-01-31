package com.jinjin.kpcausserver.common.controller;

import com.jinjin.kpcausserver.common.jwt.service.ReissueService;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@AllArgsConstructor
@RestController
public class ReissueController {

    private final ReissueService reissueService;

    //access토큰 만료시 재발급
    @PostMapping("/reissue-access-token")
    public ResponseEntity<?> reissueAccessToken(
            @RequestBody Map<String, Object> requestBody,
            HttpServletRequest request,
            HttpServletResponse response) {
        return reissueService.reissueAccessToken(requestBody, request, response);
    }
}

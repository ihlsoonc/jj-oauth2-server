package com.jinjin.kpcausserver.common.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

/*
 * SPA(Single Page Application) 컨트롤러 클래스
 * Vue 클라이언트를 빌드한 후 모든 요청을 index.html로 포워딩하여 SPA가 동작하도록 설정
 */
@Slf4j
@Controller
public class SpaController {
 
    @GetMapping("/{path:[^\\.]*}")
    public String home(HttpServletRequest request) {
        // 요청 URI 로깅
        String requestUri = request.getRequestURI();
        log.info("SPA 요청 처리 - 요청 URI: {} 를 index.html로 포워딩합니다.", requestUri);

        return "forward:/index.html"; // 요청을 index.html로 포워딩
    }
}

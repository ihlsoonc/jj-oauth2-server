package com.jinjin.kpcausserver.common.controller;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.WebRequest;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
@Controller
public class CustomErrorController implements ErrorController {
    private final ErrorAttributes errorAttributes;

    @RequestMapping("/error")
    public ResponseEntity<?> handleError(WebRequest webRequest) {
        // 에러 정보를 가져오기
        var errorDetails = errorAttributes.getErrorAttributes(webRequest, ErrorAttributeOptions.defaults());

        // 에러 정보를 포맷팅
        String formattedErrorDetails = String.format(
            "------\nStatus: %s\nError: %s\nMessage: %s\nPath: %s\n------",
            errorDetails.get("status"),
            errorDetails.get("error"),
            errorDetails.get("message"),
            errorDetails.get("path")
        );

        // 상태 코드 확인 후 로그 기록 및 뷰 반환
        int status = (int) errorDetails.get("status");
        if (status == 404) {
            // 404 상태 코드 로그 기록
            log.error("404 Not Found: \n{}", formattedErrorDetails);
            return ResponseEntity.status(status).body(errorDetails);
            // return "error/404"; // 뷰 네임 반환 (static resouce not found처리 해야함.)
        } else {
            // 기타 에러 상태 코드 로그 기록
            log.error("Error occurred with status {}: \n{}", status, formattedErrorDetails);
            return ResponseEntity.status(status).body(errorDetails);
            // return "error/general"; // 뷰 네임 반환
        }
    }

}

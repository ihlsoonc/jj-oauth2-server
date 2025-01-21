package com.jinjin.kpcloginserver.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.WebRequest;

@Controller
public class CustomErrorController implements ErrorController {
    Logger logger = LoggerFactory.getLogger(CustomErrorController.class);
    private final ErrorAttributes errorAttributes;

    public CustomErrorController(ErrorAttributes errorAttributes) {
        this.errorAttributes = errorAttributes;
    }

    @RequestMapping("/error")
    public String handleError(WebRequest webRequest) {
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
            logger.error("404 Not Found: \n{}", formattedErrorDetails);
            return "error/404"; // 뷰 네임 반환
        } else {
            // 기타 에러 상태 코드 로그 기록
            logger.error("Error occurred with status {}: \n{}", status, formattedErrorDetails);
            return "error/general"; // 뷰 네임 반환
        }
    }
}

package com.jinjin.oauth2server.error.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
public class CustomErrorController implements ErrorController {

    private final ErrorAttributes errorAttributes;

    @RequestMapping("/error")
    public ResponseEntity<Map<String, Object>> handleError(WebRequest webRequest) {

        Map<String, Object> errorDetails =
                errorAttributes.getErrorAttributes(webRequest, ErrorAttributeOptions.defaults());

        Object statusObj = errorDetails.get("status");
        int status = (statusObj instanceof Number) ? ((Number) statusObj).intValue() : 500;

        String formatted = String.format(
                "------\nStatus: %s\nError: %s\nMessage: %s\nPath: %s\n------",
                errorDetails.get("status"),
                errorDetails.get("error"),
                errorDetails.get("message"),
                errorDetails.get("path")
        );

        if (status == 404) {
            log.error("404 Not Found:\n{}", formatted);
        } else {
            log.error("Error occurred with status {}:\n{}", status, formatted);
        }

        return ResponseEntity.status(status).body(errorDetails);
    }
}

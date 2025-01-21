package com.jinjin.kpcloginserver.controller;

import com.jinjin.kpcloginserver.util.service.FileService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/files")

public class FileController {
    @Autowired
    private FileService fileService;

    // 파일 업로드 엔드포인트
    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(@RequestParam("file") MultipartFile file) throws IOException {
        Map<String, String> response = fileService.uploadFile(file);
        return ResponseEntity.ok(response);

    }

    // 파일 다운로드 엔드포인트
    @GetMapping("/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam("fileName") String fileName) {
        // FileService에서 파일 다운로드
        ResponseEntity<Resource> response = fileService.downloadFile(fileName);

        // 기존 응답 반환
        return response;

    }
}

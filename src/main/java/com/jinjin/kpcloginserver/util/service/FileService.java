package com.jinjin.kpcloginserver.util.service;

import com.jinjin.kpcloginserver.kpcloginserverApplication;
import com.jinjin.kpcloginserver.error.service.ExceptionService.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

/* 주요 메서드 설명 */
/* 1. 생성자 FileService():
      - 파일 업로드 디렉토리가 존재하지 않을 경우 디렉토리를 생성
      - 업로드 경로: application.yml에서 file.upload-dir 값 주입

/* 2. uploadFile(MultipartFile file):
      - 클라이언트로부터 업로드된 파일을 지정된 디렉토리에 저장
      - 동일한 파일 이름이 이미 존재하면 기존 파일을 Override
      - 저장된 파일 이름을 반환 */

/* 3. downloadFile(String fileName):
      - 요청된 파일 이름에 해당하는 리소스를 다운로드
      - 파일이 존재하지 않을 경우 `NotFoundException`을 발생시킴
      - 반환 타입: `Resource` 객체, 파일의 경로를 기반으로 생성 */

@Service
public class FileService {



    private final Path uploadDir;

    private static final Logger logger = LoggerFactory.getLogger(kpcloginserverApplication.class);

    // application.yml에서 file.upload-dir 값 주입
    public FileService(@Value("${file.upload-dir}") String uploadDirPath) throws IOException {
        // 먼저 경로를 초기화
        this.uploadDir = Paths.get(uploadDirPath).toAbsolutePath().normalize();
        
        // 디렉토리가 존재하지 않으면 생성
        if (!Files.exists(this.uploadDir)) {
            Files.createDirectories(this.uploadDir);
        }
        logger.info("\n\n--------- file upload directory : {}", uploadDir);

    }

    public ResponseEntity<Resource> downloadFile(String fileName) {
    try {

        // 파일 이름 검증 (경로 탐색 방지)
        if (fileName.contains("..")) {
            throw new BadRequestException("부적절한 파일 경로입니다: " + fileName);
        }

        // 파일 경로 생성
        Path filePath = uploadDir.resolve(fileName).normalize();
        
        // 리소스 생성
        Resource resource = new UrlResource(filePath.toUri());

        if (resource.exists() && resource.isReadable()) {
            // 파일 이름 UTF-8로 인코딩
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString())
                    .replace("+", "%20");

            // HTTP 응답 헤더 설정
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedFileName);

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(resource);
        } else {
            throw new NotFoundException("파일을 찾을 수 없습니다: " + fileName);
        }
    } catch (Exception e) {
        throw new RuntimeException("파일 다운로드 중 오류가 발생했습니다.", e);
    }
}

    public Map<String, String> uploadFile(MultipartFile file) throws IOException {
        // 입력 파일 유효성 검사
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("업로드할 파일이 비어 있습니다.");
        }

        // 파일 이름 정리 (불필요한 문자 제거)
        String sanitizedFileName = file.getOriginalFilename().replaceAll("[^a-zA-Z0-9가-힣._-]", "_");

        try {
            // 업로드 대상 경로 생성
            Path targetLocation = uploadDir.resolve(sanitizedFileName);

            // 파일 저장 (기존 파일 덮어쓰기 허용)
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            
            // 결과 반환 (Map 형태)
            Map<String, String> response = new HashMap<>();
            response.put("newFileName", sanitizedFileName); // 저장된 파일 이름 반환
            response.put("message", "성공적으로 업로드되었습니다.");
            return response;
        } catch (MaxUploadSizeExceededException e) {
            // 업로드 크기 초과 처리
            throw new MaxUploadSizeExceededException( 0);
        } catch (IOException e) {
            // 기타 IO 예외 처리
            throw new IOException("파일 업로드 중 오류가 발생했습니다: " + e.getMessage(), e);
        }
    }
    
}

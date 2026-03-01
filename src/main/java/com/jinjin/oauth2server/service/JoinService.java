package com.jinjin.oauth2server.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.jinjin.oauth2server.dto.UserJoinDto;
import com.jinjin.oauth2server.error.service.AppException;
import com.jinjin.oauth2server.error.service.ErrorCode;
import com.jinjin.oauth2server.oauth2.entity.UserEntity;
import com.jinjin.oauth2server.oauth2.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@Service
@Slf4j
public class JoinService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public Map<String, Object> joinProcess(UserJoinDto joinDTO) {

    log.info("🧾 [JOIN] ===== 회원가입 시작 =====");

    // ✅ DTO 원본 값 상태 (길이 기반)
    log.info("🧾 [JOIN] DTO raw len - userid={}, name={}, pw={}, email={}, mobile={}, roles={}",
            len(joinDTO.getUserid()),
            len(joinDTO.getName()),
            len(joinDTO.getPassword()),
            len(joinDTO.getEmail()),
            len(joinDTO.getMobile()),
            len(joinDTO.getRoles())
    );

    // ✅ DTO에서 값 추출
    String userid = safe(joinDTO.getUserid());
    String name = safe(joinDTO.getName());
    String password = safe(joinDTO.getPassword());
    String email = safe(joinDTO.getEmail());
    String mobile = safe(joinDTO.getMobile());

    String roles = normalizeRole(joinDTO.getRoles());

    String postcode = safe(joinDTO.getPostcode());
    String addr1 = safe(joinDTO.getAddr1());
    String addr2 = safe(joinDTO.getAddr2());

    // ✅ safe 이후 값 상태
    log.info("🧾 [JOIN] after safe - userid={}, name={}, pwPresent={}, email={}, mobile={}, roles={}",
            mask(userid),
            mask(name),
            (password != null),
            maskEmail(email),
            maskMobile(mobile),
            roles
    );

    if (name == null || password == null || mobile == null) {
        log.warn("❌ [JOIN] 필수값 누락 - name={}, pwPresent={}, mobile={}",
                name != null,
                password != null,
                mobile != null
        );
        throw new AppException(ErrorCode.BAD_REQUEST, "필수 입력값(name/password/mobile)이 누락되었습니다.");
    }

    // ✅ 중복 체크
    boolean exists = userRepository.existsBymobile(mobile);
    log.info("🔎 [JOIN] duplicate check - mobile={}, exists={}",
            maskMobile(mobile), exists);

    if (exists) {
        log.warn("❌ [JOIN] 중복 사용자 - mobile={}", maskMobile(mobile));
        throw new AppException(ErrorCode.DUPLICATE_USER, "전화번호가 중복된 사용자가 있습니다.");
    }

    // ✅ 엔티티 생성
    UserEntity data = new UserEntity();
    data.setUserid(mobile);
    data.setName(name);
    data.setPassword(passwordEncoder.encode(password));
    data.setEmail(email);
    data.setMobile(mobile);
    data.setRoles(roles);
    data.setPostcode(postcode);
    data.setAddr1(addr1);
    data.setAddr2(addr2);

    log.info("💾 [JOIN] before save - userid={}, mobile={}, roles={}",
            mask(userid),
            maskMobile(mobile),
            roles
    );

    // ✅ 저장
    UserEntity saved = userRepository.save(data);
    String newId = (saved != null ? saved.getId() : null);

    log.info("💾 [JOIN] after save - id={}, userid={}",
            mask(newId),
            mask(userid)
    );

    if (newId == null || newId.isBlank()) {
        log.error("💥 [JOIN] 저장 실패 - id null/blank");
        throw new AppException(ErrorCode.SERVER_ERROR, "회원 등록에 실패했습니다.");
    }

    // ✅ 응답
    Map<String, Object> response = new HashMap<>();
    response.put("message", "성공적으로 등록되었습니다.");
    response.put("id", newId);

    log.info("✅ [JOIN] ===== 회원가입 완료 ===== id={}", mask(newId));

    return response;
}

    // -------------------------
    // 유틸
    // -------------------------

    private static String safe(String s) {
        if (s == null) return null;
        String v = s.trim();
        return v.isEmpty() ? null : v;
    }

    /**
     * ✅ role 정규화
     * - null/blank면 USER
     * - 대문자화
     * - "ROLE_" 접두어가 없으면 붙임 (프로젝트 컨벤션에 따라 제거 가능)
     */
    private static String normalizeRole(String roles) {
        String r = safe(roles);
        if (r == null) return "ROLE_USER";

        r = r.toUpperCase();
        if (!r.startsWith("ROLE_")) {
            r = "ROLE_" + r;
        }
        return r;
    }

    private Integer len(String s) {
    return (s == null ? null : s.length());
}

private String mask(String s) {
    if (s == null) return "-";
    if (s.length() <= 2) return "*";
    return s.substring(0, 1) + "***" + s.substring(s.length() - 1);
}

private String maskEmail(String email) {
    if (email == null) return "-";
    int at = email.indexOf('@');
    if (at <= 1) return "***@***";
    return email.substring(0, 1) + "***" + email.substring(at);
}

private String maskMobile(String mobile) {
    if (mobile == null) return "-";
    String digits = mobile.replaceAll("\\D+", "");
    if (digits.length() < 7) return "***";
    return digits.substring(0, 3) + "****" + digits.substring(digits.length() - 4);
}
}
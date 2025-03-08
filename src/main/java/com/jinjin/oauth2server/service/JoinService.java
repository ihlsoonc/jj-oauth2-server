
package com.jinjin.oauth2server.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.jinjin.oauth2server.dto.UserJoinDto;
import com.jinjin.oauth2server.entity.UserEntity;
import com.jinjin.oauth2server.error.service.ExceptionService.*;
import com.jinjin.oauth2server.repository.UserRepository;

import lombok.AllArgsConstructor;

/* 주요 메서드 설명 */
/* 1. RegisterService 생성자:
      - `UserRepository`와 `BCryptPasswordEncoder`를 초기화
      - 사용자 데이터 저장 및 비밀번호 암호화를 위한 의존성 주입 */
      
/* 2. registerProcess(UserRegistrationDto joinDTO):
      - 사용자 등록 프로세스를 처리하는 메서드
      - 주요 기능:
        1) DTO에서 사용자 입력 데이터(username, password, email, mobile, role) 추출
        2) 전화번호 중복 여부 확인
            - 중복된 경우 `DuplicateKeyException` 발생
        3) `UserEntity` 객체를 생성하고 값 설정
            - 비밀번호는 `BCryptPasswordEncoder`로 암호화하여 저장
        4) 사용자 데이터를 `UserRepository`를 통해 저장
        5) 저장 성공 여부를 확인하고 응답 메시지 반환
        6) 저장 실패 시 `ZeroAffectedRowException` 발생 */


@AllArgsConstructor
@Service
public class JoinService {

    private UserRepository userRepository;
    private BCryptPasswordEncoder bCryptPasswordEncoder;

    public Map<String, Object> joinProcess(UserJoinDto joinDTO) {

        // DTO에서 값 추출
        String userid = joinDTO.getMobile();
        String name = joinDTO.getName();
        String password = joinDTO.getPassword();
        String email = joinDTO.getEmail();
        String mobile = joinDTO.getMobile();
        String roles = joinDTO.getRoles();
        String postcode = joinDTO.getPostcode();
        String addr1 = joinDTO.getAddr1();
        String addr2 = joinDTO.getAddr2();
        // 응답 객체 초기화
        Map<String, Object> response = new HashMap<>();
    
        // 중복 사용자 확인
        Boolean isExist = userRepository.existsBymobile(mobile);
        if (isExist) {
            throw new CustomDuplicateKeyException("전화번호가 중복된 사용자가 있습니다.");
        }
    
        // UserEntity 객체 생성 및 값 설정
        UserEntity data = new UserEntity();
        data.setName(name);
        data.setPassword(bCryptPasswordEncoder.encode(password));
        data.setEmail(email);
        data.setMobile(mobile);
        if (roles != null) {
            roles = roles.toUpperCase();      // 대문자로 변환
        } else {
            roles ="USER";                    // 기본 role은 user
        }
        data.setRoles(roles);
        
        data.setUserid(userid);
        data.setPostcode(postcode);
        data.setAddr1(addr1);
        data.setAddr2(addr2);
        // 저장 및 ID 확인
        String newId = userRepository.save(data).getId();
    
        // 결과 처리
        if (newId != "") {
            response.put("message", "성공적으로 등록되었습니다.");
            return response;
        } else {
            throw new ZeroAffectedRowException(null);
        }
    }
    
}
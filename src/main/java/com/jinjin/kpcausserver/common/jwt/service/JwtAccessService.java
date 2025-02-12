package com.jinjin.kpcausserver.common.jwt.service;

import com.jinjin.kpcausserver.common.error.service.ExceptionService.ServerException;
import com.jinjin.kpcausserver.common.jwt.mapper.AccessMapper;
import com.jinjin.kpcausserver.common.jwt.repository.RefreshRepository;
import com.jinjin.kpcausserver.common.error.service.ExceptionService.CustomUnauthorizedException;
import com.jinjin.kpcausserver.common.error.service.ExceptionService.JwtAccessException;
import com.jinjin.kpcausserver.user.entity.UserEntity;
import com.jinjin.kpcausserver.user.repository.UserRepository;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@AllArgsConstructor
@Service
public class JwtAccessService {

    private final JWTUtil jwtUtil;
    private final AccessMapper accessMapper;
    private final UserRepository userRepository;
    private final RefreshRepository refreshRepository;

    public Map<String, Object> insertJwtAccess(Map<String, Object> requestBody, HttpServletRequest request) {
        try {
            // Authorization 헤더에서 JWT 토큰 추출
            String authToken = jwtUtil.getAccessTokenFromHeader(request);
            String refreshToken = jwtUtil.getRefreshTokenFromCookies(request, "Refresh");
            if (refreshToken == null) {            //jwtFilter를 거치므로 access는 유효함. refresh 존재만 check
                throw new JwtAccessException("No Authorization header or refresh cookie. in insertJwtAcces");
            }

            //이미 있는 정보가 있다면 삭제
            accessMapper.deleteAccessByUserId(requestBody);  // AccessMapper를 사용하여 삭제
            String userid = (String) requestBody.get("userid");
            UserEntity userData = userRepository.findByuserid(userid);
            
            //추출한 토큰 정보 기록
            Date accessExpirationDate = new Date(System.currentTimeMillis());   //필요한 경우 추가 처리,현재는 의미없음
            Date refreshExpirationDate = new Date(System.currentTimeMillis());  //필요한 경우 추가 처리,현재는 의미없음
            Map<String, Object> params = new HashMap<>();
            params.put("userid",userid);
            params.put("user_uuid",userData.getId());
            params.put("username",userData.getUsername());
            params.put("access",authToken);
            params.put("access_expiration",accessExpirationDate);
            params.put("refresh",refreshToken);
            params.put("refresh_expiration",refreshExpirationDate);

            int affectedRows = accessMapper.insertAccess(params);
            if (affectedRows > 0) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Access 데이터가 성공적으로 등록되었습니다.");
                response.put("user_uuid", userData.getId());
                return response;
            } else {
                throw new JwtAccessException("Access에 토큰 정보를 등록에서 오류가 발생하였습니다.");
            }
        } catch (JwtAccessException e) {
            throw e;

        } catch (Exception e) {
            throw new ServerException("insertJwtAccess 중 오류가 발생하였습니다.", e);
        }
    }

    public Map<String, Object> getJwtAccess(Map<String, Object> requestBody) {
        try{
            Map<String, Object>  tokenInfo  = accessMapper.getAccessByUserUUID(requestBody);
            int affectedRows = accessMapper.deleteAccessByUserUUID(requestBody);        //조회 후 삭제

            Map<String, Object> response = new HashMap<>();
            if (tokenInfo != null) {
                String authToken = (String) tokenInfo.get("access");
                String roleFromToken =jwtUtil.getRole(authToken);
                response.put("access", tokenInfo.get("access"));
                response.put("refresh", tokenInfo.get("refresh"));
                response.put("username", tokenInfo.get("username"));
                response.put("userid", tokenInfo.get("userid"));
                response.put("role", roleFromToken);
                return response;
            } else {
                throw new JwtAccessException("access token정보를 찾을수 없습니다.");
            }
        } catch (JwtAccessException e) {
            throw e;

        } catch (Exception e) {
            throw new ServerException("getJwtAccess 처리 중 오류가 발생하였습니다.", e);
        }
    }
    public Map<String, Object> checkJwtValid(Map<String, Object> requestBody, HttpServletRequest request) {
    
        // Authorization 헤더에서 JWT 토큰 추출
        String refreshToken = jwtUtil.getRefreshTokenFromCookies(request, "Refresh");
        if ( refreshToken == null) {        //jwtFilter를 거치므로 null만 check
            throw new CustomUnauthorizedException("No refresh. in header in checkJwtValid.");
        }
        if (refreshRepository.existsByrefresh(refreshToken))    {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "User is loggedin.");
            return response;
        } else {
            throw new CustomUnauthorizedException("No refresh. in DB.");
        }
    }
}

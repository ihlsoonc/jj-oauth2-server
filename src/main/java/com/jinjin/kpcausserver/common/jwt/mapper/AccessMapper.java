package com.jinjin.kpcausserver.common.jwt.mapper;

import org.apache.ibatis.annotations.Mapper;
import java.util.Map;

@Mapper
public interface AccessMapper {

    // access 등록
    int insertAccess(Map<String, Object> request);

    // user_uuid로 access 정보 조회
    Map<String, Object> getAccessByUserUUID(Map<String, Object> request);

    // user_uuid로 access 정보 삭제
    int deleteAccessByUserUUID(Map<String, Object> request);

    // userid로 access 정보 삭제
    int deleteAccessByUserId(Map<String, Object> request);
}

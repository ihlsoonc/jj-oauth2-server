package com.jinjin.oauth2server.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jinjin.oauth2server.entity.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, String> {
    Boolean existsByusername(String username);
    
    Optional<UserEntity> findByUsername(String username);
    
    Optional<UserEntity> findByMobile(String username);

    UserEntity findByuserid(String userid);

    Boolean existsBymobile(String mobile);

    Boolean existsByemail(String email);


}


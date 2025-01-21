package com.jinjin.kpcloginserver.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jinjin.kpcloginserver.user.entity.UserEntity;

public interface UserRepository extends JpaRepository<UserEntity, Integer> {
    Boolean existsByusername(String username);
    
    UserEntity findByusername(String username);
    
    UserEntity findBytelno(String telno);

    Boolean existsBytelno(String telno);

    Boolean existsByemail(String email);
}


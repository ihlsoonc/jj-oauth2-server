package com.jinjin.kpcausserver.common.jwt.entity;

import java.util.Date;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/*
 * refresh token기록
 */

@Getter
@Setter
@Entity
@Table(name = "refresh") 
public class RefreshEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String refresh;
    private Date expiration;

}
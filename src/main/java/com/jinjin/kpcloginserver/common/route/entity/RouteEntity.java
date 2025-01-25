package com.jinjin.kpcloginserver.common.route.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
@Table(name = "route", schema = "kpcdata")
public class RouteEntity {
    @Id
    private String key; // Route의 key (Primary Key)

    private String module; // Route의 module


}

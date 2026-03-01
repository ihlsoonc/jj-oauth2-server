
/*
 * MyBatisConfig
 * Spring Boot 환경에서 MyBatis를 사용하기 위한 기본 설정 클래스
 */
package com.jinjin.oauth2server.config;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

import com.jinjin.oauth2server.loggingFilter.MyBatisLoggingInterceptor;

import javax.sql.DataSource;

@Configuration
// MyBatis Mapper 인터페이스(@Mapper) 스캔 경로 지정

public class MyBatisConfig {


    @Bean
    public SqlSessionFactory sqlSessionFactory(
            DataSource dataSource,
            @Value("${sqlLogging}") String sqlLogging) throws Exception {

        SqlSessionFactoryBean sessionFactoryBean = new SqlSessionFactoryBean();

        // Spring DataSource를 MyBatis에 연결
        sessionFactoryBean.setDataSource(dataSource);

        // Mapper XML 파일 로드
        sessionFactoryBean.setMapperLocations(
            new PathMatchingResourcePatternResolver().getResources("classpath:mapper/*.xml")
        );

        // sqlLogging 설정이 활성화된 경우 SQL 로그 출력
        // sqlLogging 설정은 application.yml에서 정의함
        if ("yes".equalsIgnoreCase(sqlLogging) || "y".equalsIgnoreCase(sqlLogging)) {
            sessionFactoryBean.setPlugins(new MyBatisLoggingInterceptor());
        }

        return sessionFactoryBean.getObject();
    }

}

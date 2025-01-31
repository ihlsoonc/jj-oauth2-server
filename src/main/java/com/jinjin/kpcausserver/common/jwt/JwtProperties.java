/* 주요 클래스 설명 */
/* - JwtProperties:
       jwt설정 */
/* 주요 필드 설명 */
/* - accessTokenExpiration:
       Access Token의 유효 기간(밀리초 단위)
   - refreshTokenExpiration:
       Refresh Token의 유효 기간(밀리초 단위)
   - cookieMaxAge:
       쿠키의 유효 기간(초 단위)
*/

package com.jinjin.kpcausserver.common.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private Long accessTokenExpiration;
    private Long refreshTokenExpiration;
    private Integer cookieMaxAge;
    private String reissusRefresh;
}

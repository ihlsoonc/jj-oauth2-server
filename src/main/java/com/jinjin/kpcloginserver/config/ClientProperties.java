package com.jinjin.kpcloginserver.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

// yml client.web-ports를 읽어오는 클래스(개발 중에 cors origin설정을 위해)
@Component
@ConfigurationProperties(prefix = "client") // client를 prefix로 사용
public class ClientProperties {

    private List<String> webPorts = new ArrayList<>(); // 기본값으로 빈 리스트 설정

    public List<String> getWebPorts() {
        return webPorts;
    }

    public void setWebPorts(List<String> webPorts) {
        this.webPorts = webPorts;
    }
}

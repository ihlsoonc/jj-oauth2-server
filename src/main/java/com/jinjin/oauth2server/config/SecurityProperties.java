package com.jinjin.oauth2server.config;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

// yml security : permit-all-paths를 를 읽어오는 클래스
@Component
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {
    private List<String> permitAllPaths;

    public List<String> getPermitAllPaths() {
        return permitAllPaths;
    }

    public void setPermitAllPaths(List<String> permitAllPaths) {
        this.permitAllPaths = permitAllPaths;
    }
}

package com.jinjin.kpcloginserver.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;

/*
 * SPA(Single Page Application) 컨트롤러 클래스
 * Vue 클라이언트를 빌드한 후 모든 요청을 index.html로 포워딩하여 SPA가 동작하도록 설정
 */

@Controller
public class SpaController {

    @Controller
    public class HomeController {

        private static final Logger logger = LoggerFactory.getLogger(HomeController.class);

        /*
         * Get 요청을 처리하는 메서드
         * 경로에 '.'이 포함되지 않은 모든 요청을 index.html로 포워딩.
         * 이 설정은 SPA에서 클라이언트 라우팅을 지원하기 위해 필요.
         */
        
         @GetMapping(value = {
            "/kpclogin", 
            "/kpcmain", 
            "/kpcplayer",
            "/kpctraining",
            "/kpcoperation"
        })
      public String getIndex(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        // 포워드된 요청인지 확인
        if (request.getAttribute("isForwarded") != null) {
            logger.warn("\n\n------------------ Already forwarded, skipping forwarded request: {}\n", requestUri);
            return null; // 더 이상 처리하지 않음
        }

        // 포워드 플래그 설정
        request.setAttribute("isForwarded", true);

        // 요청 경로별로 index page로 forward 

        if (requestUri.startsWith("/kpclogin")) {
            logger.info("\n\n------------------ /kpclogin Request forwarded to /indexkpclogin.html ---- url:{}\n",requestUri);
            return "forward:/indexkpclogin.html"; // 리다이렉트
        }

        if (requestUri.startsWith("/kpcmain")) {
            logger.info("\n\n------------------ /kpcmain Request forwarded to /indexkpcmainhtml ---- url:{}\n",requestUri);
            return "forward:/indexkpcmain.html"; // 리다이렉트
        }

        if (requestUri.startsWith("/kpcplayer"))  {
            logger.info("\n\n------------------ /kpcplayer Request forwarded to /indexkpcplayer.html ---- url:{}\n",requestUri);
            return "forward:/indexkpcplayer.html"; // 리다이렉트
        }

        if (requestUri.startsWith("/kpctraining")) {
            logger.info("\n\n------------------ /kpctraining Request forwarded to /indexkpctraining.html ---- url:{}\n",requestUri);
            return "forward:/indexkpctraining.html"; // 리다이렉트
        }

        if (requestUri.startsWith("/kpcoperation")) {
            logger.info("\n\n------------------ /kpcoperation Request forwarded to /indexkpcoperation.html ---- url:{}\n",requestUri);
            return "forward:/indexkpcoperation.html"; // 리다이렉트
        }

        // // 그 외의 경로는 index.html로 처리
        logger.warn("\n\n------------------others Request forwarded to index.html ---- url:{}\n",requestUri);
        return "forward:/index.html"; // index.html로 리다이렉트
    }
    }
}

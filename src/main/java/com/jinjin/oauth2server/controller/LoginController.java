package com.jinjin.oauth2server.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Slf4j
@Controller
public class LoginController {

  @GetMapping("/login")
  public String login(HttpServletRequest request, Model model) {

    // ✅ CSRF 토큰을 뷰에 확실히 전달 (Mustache에서 {{_csrf.token}} 사용 가능)
    CsrfToken csrf = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
    model.addAttribute("_csrf", csrf);

    // ✅ 쿼리 파라미터로 error/logout 표시
    model.addAttribute("error", request.getParameter("error") != null);
    model.addAttribute("logout", request.getParameter("logout") != null);

    return "loginPage"; // templates/login.mustache
  }
}
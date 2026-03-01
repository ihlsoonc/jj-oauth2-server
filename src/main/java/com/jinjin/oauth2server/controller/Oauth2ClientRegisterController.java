package com.jinjin.oauth2server.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.jinjin.oauth2server.dto.Oauht2ClientRegisterDTO;
import com.jinjin.oauth2server.oauth2.entity.RegisterEntity;
import com.jinjin.oauth2server.service.RegisterService;

import lombok.AllArgsConstructor;

@AllArgsConstructor
@Controller
public class Oauth2ClientRegisterController {

    private final RegisterService registerService;


    @GetMapping("/register")
    public String registerPage() {
        
        return "registerPage";
    }

    @PostMapping("/register")
    @ResponseBody
    public RegisterEntity register(Oauht2ClientRegisterDTO dto) {
        
        return registerService.register(dto);
    }
    
}
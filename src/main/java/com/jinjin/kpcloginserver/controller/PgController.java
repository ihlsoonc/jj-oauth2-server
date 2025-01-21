package com.jinjin.kpcloginserver.controller;

import com.jinjin.kpcloginserver.payment.PgProperties;
import com.jinjin.kpcloginserver.payment.service.PgService;
import com.jinjin.kpcloginserver.payment.service.PgServiceMobile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

@Controller
@RequestMapping("/api")
public class PgController {

@Autowired
    private PgService pgService;
@Autowired
    private PgServiceMobile pgServiceMobile;

    private final PgProperties pgProperties;

    @Autowired
    public PgController(PgProperties pgProperties) {
        this.pgProperties = pgProperties;
    }

    //결제 요청 : PC
    @GetMapping("/pgstart")
    public ModelAndView pgStartGet(@RequestParam Map<String, Object> params) {
        ModelAndView pgstart = pgService.pgStart(params);
        return pgstart;
    }

    //결제 요청에 대한 응답 및 승인 요청 : PC
    @GetMapping("/pgstart-mobile")
    public ModelAndView pgStartGetMobile(@RequestParam Map<String, Object> params) {
        ModelAndView pgstart = pgServiceMobile.pgStartMobile(params);
        return pgstart;
    }
    
    //결제 요청 : mobile
    @PostMapping("/pgreturn")
    public ModelAndView pgReturnPost(@RequestBody String requestBody) {
        ModelAndView pgreturn = pgService.pgReturn(requestBody);
        return pgreturn;
    }

    //결제 요청에 대한 응답 및 승인 요청 : mobile
    @PostMapping("/pgreturn-mobile")
    public ModelAndView pgReturnPostMobile(@RequestBody String requestBody) {
        ModelAndView pgreturn = pgServiceMobile.pgReturnMobile(requestBody);
        return pgreturn;
    }

    //결제 창 close시 리턴 주소
    @GetMapping("/pgclose")
    public ModelAndView closePage() {
        ModelAndView pgclose = new ModelAndView();
        pgclose.setViewName(pgProperties.getView("close"));
        return pgclose;
    }
}


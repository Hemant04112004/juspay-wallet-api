package com.juspay.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class UIController {

    @GetMapping({"/", "/index.html"})
    public String index() {
        return "forward:/index.html";
    }
}

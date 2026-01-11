package com.seerworks.ai.rag.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/intro")
public class StartUpController {

    @RequestMapping({"/",""})
    public String getInfo() {
        return "This is a test controller";
    }

    



}

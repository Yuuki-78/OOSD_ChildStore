package com.oosd.childstore.home;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/error/403")
    public String accessDenied() {
        return "error/403";
    }
}

package com.ceylonguidehub.controller;

import com.ceylonguidehub.service.GuideService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final GuideService guideService;

    public HomeController(GuideService guideService) {
        this.guideService = guideService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("featured", guideService.featured());
        return "index";
    }
}

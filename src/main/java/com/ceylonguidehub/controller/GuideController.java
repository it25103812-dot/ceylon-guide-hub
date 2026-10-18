package com.ceylonguidehub.controller;

import com.ceylonguidehub.dto.GuideSearchCriteria;
import com.ceylonguidehub.entity.GuideProfile;
import com.ceylonguidehub.service.GuideService;
import com.ceylonguidehub.service.ReviewService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class GuideController {
    private final GuideService guideService;
    private final ReviewService reviewService;

    public GuideController(GuideService guideService, ReviewService reviewService) {
        this.guideService = guideService;
        this.reviewService = reviewService;
    }

    @GetMapping("/guides")
    public String list(@ModelAttribute("criteria") GuideSearchCriteria criteria, Model model) {
        Page<GuideProfile> page = guideService.search(criteria);
        model.addAttribute("page", page);
        return "guides/list";
    }

    @GetMapping("/guides/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("guide", guideService.findById(id));
        model.addAttribute("reviews", reviewService.forGuide(id));
        return "guides/detail";
    }
}

package com.ceylonguidehub.controller;

import com.ceylonguidehub.dto.GuideForm;
import com.ceylonguidehub.entity.GuideProfile;
import com.ceylonguidehub.exception.BusinessRuleException;
import com.ceylonguidehub.service.BookingService;
import com.ceylonguidehub.service.GuideService;
import com.ceylonguidehub.service.ReviewService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/guide")
public class GuideDashboardController {
    private final GuideService guideService;
    private final BookingService bookingService;
    private final ReviewService reviewService;

    public GuideDashboardController(GuideService guideService, BookingService bookingService, ReviewService reviewService) {
        this.guideService = guideService;
        this.bookingService = bookingService;
        this.reviewService = reviewService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        GuideProfile g = guideService.findByUserEmail(principal.getName());
        model.addAttribute("guide", g);
        model.addAttribute("bookings", bookingService.forGuide(principal.getName()));
        model.addAttribute("reviews", reviewService.forGuide(g.getId()));
        return "guide/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        GuideProfile g = guideService.findByUserEmail(principal.getName());
        model.addAttribute("form", GuideForm.from(g));
        model.addAttribute("guide", g);
        return "guide/profile";
    }

    @PostMapping("/profile")
    public String saveProfile(@Valid @ModelAttribute("form") GuideForm form, BindingResult result,
                              Principal principal, Model model, RedirectAttributes redirect) {
        GuideProfile g = guideService.findByUserEmail(principal.getName());
        if (result.hasErrors()) {
            model.addAttribute("guide", g);
            return "guide/profile";
        }
        guideService.update(g.getId(), form);
        redirect.addFlashAttribute("success", "Profile saved.");
        return "redirect:/guide/dashboard";
    }

    @PostMapping("/bookings/{id}/{action}")
    public String act(@PathVariable Long id, @PathVariable String action, Principal principal,
                      RedirectAttributes redirect) {
        try {
            switch (action) {
                case "confirm" -> bookingService.confirmByGuide(id, principal.getName());
                case "reject" -> bookingService.rejectByGuide(id, principal.getName());
                case "complete" -> bookingService.completeByGuide(id, principal.getName());
                default -> throw new BusinessRuleException("Unknown action: " + action);
            }
            redirect.addFlashAttribute("success", "Booking updated.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/guide/dashboard";
    }
}

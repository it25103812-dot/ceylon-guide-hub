package com.ceylonguidehub.controller;

import com.ceylonguidehub.dto.BookingForm;
import com.ceylonguidehub.entity.Review;
import com.ceylonguidehub.exception.BusinessRuleException;
import com.ceylonguidehub.service.BookingService;
import com.ceylonguidehub.service.GuideService;
import com.ceylonguidehub.service.ReviewService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BookingController {
    private final BookingService bookingService;
    private final GuideService guideService;
    private final ReviewService reviewService;

    public BookingController(BookingService bookingService, GuideService guideService, ReviewService reviewService) {
        this.bookingService = bookingService;
        this.guideService = guideService;
        this.reviewService = reviewService;
    }

    @GetMapping("/bookings/new")
    public String newBooking(@RequestParam Long guideId, Model model) {
        BookingForm form = new BookingForm();
        form.setGuideId(guideId);
        model.addAttribute("form", form);
        model.addAttribute("guide", guideService.findById(guideId));
        return "bookings/form";
    }

    @PostMapping("/bookings")
    public String create(@Valid @ModelAttribute("form") BookingForm form, BindingResult result,
                         Principal principal, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                bookingService.create(principal.getName(), form);
                redirect.addFlashAttribute("success", "Booking request sent. The guide will confirm shortly.");
                return "redirect:/my/bookings";
            } catch (BusinessRuleException ex) {
                result.reject("booking.rule", ex.getMessage());
            }
        }
        model.addAttribute("guide", guideService.findById(form.getGuideId()));
        return "bookings/form";
    }

    @GetMapping("/my/bookings")
    public String myBookings(Principal principal, Model model) {
        model.addAttribute("bookings", bookingService.forTourist(principal.getName()));
        Map<Long, Review> reviewed = new HashMap<>();
        for (Review r : reviewService.forTourist(principal.getName())) {
            reviewed.put(r.getBooking().getId(), r);
        }
        model.addAttribute("reviewed", reviewed);
        return "bookings/my";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            bookingService.cancelByTourist(id, principal.getName());
            redirect.addFlashAttribute("success", "Booking cancelled.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/my/bookings";
    }
}

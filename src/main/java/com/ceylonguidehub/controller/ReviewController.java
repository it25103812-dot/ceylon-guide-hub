package com.ceylonguidehub.controller;

import com.ceylonguidehub.dto.ReviewForm;
import com.ceylonguidehub.entity.Booking;
import com.ceylonguidehub.entity.Review;
import com.ceylonguidehub.exception.BusinessRuleException;
import com.ceylonguidehub.service.BookingService;
import com.ceylonguidehub.service.ReviewService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReviewController {
    private final ReviewService reviewService;
    private final BookingService bookingService;

    public ReviewController(ReviewService reviewService, BookingService bookingService) {
        this.reviewService = reviewService;
        this.bookingService = bookingService;
    }

    @GetMapping("/reviews/new")
    public String newReview(@RequestParam Long bookingId, Principal principal, Model model) {
        Booking booking = bookingService.findForTourist(bookingId, principal.getName());
        ReviewForm form = new ReviewForm();
        form.setBookingId(bookingId);
        model.addAttribute("form", form);
        model.addAttribute("booking", booking);
        model.addAttribute("action", "/reviews");
        return "reviews/form";
    }

    @PostMapping("/reviews")
    public String create(@Valid @ModelAttribute("form") ReviewForm form, BindingResult result,
                         Principal principal, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                reviewService.create(principal.getName(), form);
                redirect.addFlashAttribute("success", "Thanks for your review!");
                return "redirect:/my/bookings";
            } catch (BusinessRuleException ex) {
                result.reject("review.rule", ex.getMessage());
            }
        }
        model.addAttribute("booking", bookingService.findForTourist(form.getBookingId(), principal.getName()));
        model.addAttribute("action", "/reviews");
        return "reviews/form";
    }

    @GetMapping("/reviews/{id}/edit")
    public String edit(@PathVariable Long id, Principal principal, Model model) {
        Review r = reviewService.findOwned(id, principal.getName());
        ReviewForm form = new ReviewForm();
        form.setBookingId(r.getBooking().getId());
        form.setRating(r.getRating());
        form.setComment(r.getComment());
        model.addAttribute("form", form);
        model.addAttribute("booking", r.getBooking());
        model.addAttribute("action", "/reviews/" + id);
        return "reviews/form";
    }

    @PostMapping("/reviews/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") ReviewForm form,
                         BindingResult result, Principal principal, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("booking", reviewService.findOwned(id, principal.getName()).getBooking());
            model.addAttribute("action", "/reviews/" + id);
            return "reviews/form";
        }
        reviewService.update(id, principal.getName(), form);
        redirect.addFlashAttribute("success", "Review updated.");
        return "redirect:/my/bookings";
    }

    @PostMapping("/reviews/{id}/delete")
    public String delete(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        reviewService.deleteOwned(id, principal.getName());
        redirect.addFlashAttribute("success", "Review deleted.");
        return "redirect:/my/bookings";
    }
}

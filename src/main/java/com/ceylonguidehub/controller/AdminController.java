package com.ceylonguidehub.controller;

import com.ceylonguidehub.dto.GuideForm;
import com.ceylonguidehub.dto.RegisterForm;
import com.ceylonguidehub.dto.UserEditForm;
import com.ceylonguidehub.entity.BookingStatus;
import com.ceylonguidehub.entity.GuideProfile;
import com.ceylonguidehub.entity.Role;
import com.ceylonguidehub.entity.User;
import com.ceylonguidehub.exception.BusinessRuleException;
import com.ceylonguidehub.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final AdminService adminService;
    private final UserService userService;
    private final GuideService guideService;
    private final BookingService bookingService;
    private final ReviewService reviewService;

    public AdminController(AdminService adminService, UserService userService, GuideService guideService,
                           BookingService bookingService, ReviewService reviewService) {
        this.adminService = adminService;
        this.userService = userService;
        this.guideService = guideService;
        this.bookingService = bookingService;
        this.reviewService = reviewService;
    }

    @ModelAttribute("roles")
    public Role[] roles() { return Role.values(); }

    @ModelAttribute("statuses")
    public BookingStatus[] statuses() { return BookingStatus.values(); }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("stats", adminService.stats());
        model.addAttribute("recent", adminService.recentBookings());
        return "admin/dashboard";
    }

    // ---------- users ----------
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @GetMapping("/users/new")
    public String newUser(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "admin/user-new";
    }

    @PostMapping("/users")
    public String createUser(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                             RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "admin/user-new";
        }
        try {
            userService.create(form);
        } catch (BusinessRuleException ex) {
            result.rejectValue("email", "duplicate", ex.getMessage());
            return "admin/user-new";
        }
        redirect.addFlashAttribute("success", "User created.");
        return "redirect:/admin/users";
    }

    @GetMapping("/users/{id}/edit")
    public String editUser(@PathVariable Long id, Model model) {
        User u = userService.findById(id);
        UserEditForm form = new UserEditForm();
        form.setFullName(u.getFullName());
        form.setRole(u.getRole());
        form.setEnabled(u.isEnabled());
        model.addAttribute("form", form);
        model.addAttribute("user", u);
        return "admin/user-edit";
    }

    @PostMapping("/users/{id}")
    public String updateUser(@PathVariable Long id, @Valid @ModelAttribute("form") UserEditForm form,
                             BindingResult result, Model model, Principal principal, RedirectAttributes redirect) {
        User u = userService.findById(id);
        if (u.getEmail().equalsIgnoreCase(principal.getName())
                && (form.getRole() != Role.ADMIN || !form.isEnabled())) {
            result.reject("self", "You cannot remove your own admin role or disable your own account.");
        }
        if (!result.hasErrors()) {
            try {
                userService.update(id, form);
                redirect.addFlashAttribute("success", "User updated.");
                return "redirect:/admin/users";
            } catch (BusinessRuleException ex) {
                result.reject("rule", ex.getMessage());
            }
        }
        model.addAttribute("user", u);
        return "admin/user-edit";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            userService.delete(id, principal.getName());
            redirect.addFlashAttribute("success", "User deleted.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    // ---------- guides ----------
    @GetMapping("/guides")
    public String guides(Model model) {
        model.addAttribute("guides", guideService.findAll());
        return "admin/guides";
    }

    @GetMapping("/guides/{id}/edit")
    public String editGuide(@PathVariable Long id, Model model) {
        GuideProfile g = guideService.findById(id);
        model.addAttribute("form", GuideForm.from(g));
        model.addAttribute("guide", g);
        return "admin/guide-edit";
    }

    @PostMapping("/guides/{id}")
    public String updateGuide(@PathVariable Long id, @Valid @ModelAttribute("form") GuideForm form,
                              BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("guide", guideService.findById(id));
            return "admin/guide-edit";
        }
        guideService.update(id, form);
        redirect.addFlashAttribute("success", "Guide updated.");
        return "redirect:/admin/guides";
    }

    @PostMapping("/guides/{id}/verified")
    public String setVerified(@PathVariable Long id, @RequestParam boolean value, RedirectAttributes redirect) {
        guideService.setVerified(id, value);
        redirect.addFlashAttribute("success", value ? "Guide verified." : "Verification removed.");
        return "redirect:/admin/guides";
    }

    @PostMapping("/guides/{id}/active")
    public String setActive(@PathVariable Long id, @RequestParam boolean value, RedirectAttributes redirect) {
        guideService.setActive(id, value);
        redirect.addFlashAttribute("success", value ? "Guide activated." : "Guide deactivated.");
        return "redirect:/admin/guides";
    }

    @PostMapping("/guides/{id}/delete")
    public String deleteGuide(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            guideService.delete(id);
            redirect.addFlashAttribute("success", "Guide profile deleted.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/guides";
    }

    // ---------- bookings ----------
    @GetMapping("/bookings")
    public String bookings(Model model) {
        model.addAttribute("bookings", bookingService.findAll());
        return "admin/bookings";
    }

    @PostMapping("/bookings/{id}/status")
    public String setBookingStatus(@PathVariable Long id, @RequestParam BookingStatus status,
                                   RedirectAttributes redirect) {
        bookingService.adminSetStatus(id, status);
        redirect.addFlashAttribute("success", "Booking status updated.");
        return "redirect:/admin/bookings";
    }

    @PostMapping("/bookings/{id}/delete")
    public String deleteBooking(@PathVariable Long id, RedirectAttributes redirect) {
        bookingService.adminDelete(id);
        redirect.addFlashAttribute("success", "Booking deleted.");
        return "redirect:/admin/bookings";
    }

    // ---------- reviews ----------
    @GetMapping("/reviews")
    public String reviews(Model model) {
        model.addAttribute("reviews", reviewService.findAll());
        return "admin/reviews";
    }

    @PostMapping("/reviews/{id}/delete")
    public String deleteReview(@PathVariable Long id, RedirectAttributes redirect) {
        reviewService.adminDelete(id);
        redirect.addFlashAttribute("success", "Review deleted.");
        return "redirect:/admin/reviews";
    }
}

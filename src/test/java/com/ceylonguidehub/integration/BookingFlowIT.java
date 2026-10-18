package com.ceylonguidehub.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ceylonguidehub.dto.RegisterForm;
import com.ceylonguidehub.entity.*;
import com.ceylonguidehub.repository.BookingRepository;
import com.ceylonguidehub.repository.GuideProfileRepository;
import com.ceylonguidehub.repository.ReviewRepository;
import com.ceylonguidehub.service.UserService;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BookingFlowIT {
    static final String TOURIST = "tourist@flow.dev";
    static final String TOURIST2 = "tourist2@flow.dev";
    static final String GUIDE = "guide@flow.dev";

    @Autowired MockMvc mvc;
    @Autowired UserService userService;
    @Autowired GuideProfileRepository guides;
    @Autowired BookingRepository bookings;
    @Autowired ReviewRepository reviews;

    GuideProfile guide;

    @BeforeEach
    void setUp() {
        create("Tourist One", TOURIST, Role.TOURIST);
        create("Tourist Two", TOURIST2, Role.TOURIST);
        create("Guide One", GUIDE, Role.GUIDE);
        guide = guides.findByUserEmailIgnoreCase(GUIDE).orElseThrow();
    }

    private void create(String name, String email, Role role) {
        RegisterForm f = new RegisterForm();
        f.setFullName(name);
        f.setEmail(email);
        f.setPassword("password1");
        f.setRole(role);
        userService.create(f);
    }

    private org.springframework.test.web.servlet.ResultActions book(String email, LocalDate date) throws Exception {
        return mvc.perform(post("/bookings").with(user(email).roles("TOURIST")).with(csrf())
                .param("guideId", guide.getId().toString())
                .param("tourDate", date.toString())
                .param("durationHours", "3").param("numberOfPeople", "2"));
    }

    @Test
    void touristCanRequestBooking_priceIsRateTimesHours() throws Exception {
        book(TOURIST, LocalDate.now().plusDays(7))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/my/bookings"));
        assertThat(bookings.count()).isEqualTo(1);
        Booking b = bookings.findAll().get(0);
        assertThat(b.getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(b.getTotalPrice()).isEqualByComparingTo("60.00"); // starter rate 20.00 x 3h
    }

    @Test
    void pastDateFailsValidation() throws Exception {
        book(TOURIST, LocalDate.now().minusDays(1))
                .andExpect(status().isOk()).andExpect(view().name("bookings/form"))
                .andExpect(model().attributeHasFieldErrors("form", "tourDate"));
        assertThat(bookings.count()).isZero();
    }

    @Test
    void confirmedDateCannotBeDoubleBooked() throws Exception {
        LocalDate date = LocalDate.now().plusDays(10);
        book(TOURIST, date);
        Long id = bookings.findAll().get(0).getId();
        mvc.perform(post("/guide/bookings/{id}/confirm", id).with(user(GUIDE).roles("GUIDE")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(bookings.findById(id).orElseThrow().getStatus()).isEqualTo(BookingStatus.CONFIRMED);

        book(TOURIST2, date).andExpect(status().isOk()).andExpect(view().name("bookings/form"));
        assertThat(bookings.count()).isEqualTo(1);
    }

    @Test
    void otherGuideCannotConfirm() throws Exception {
        book(TOURIST, LocalDate.now().plusDays(4));
        Long id = bookings.findAll().get(0).getId();
        create("Other Guide", "other@flow.dev", Role.GUIDE);
        mvc.perform(post("/guide/bookings/{id}/confirm", id).with(user("other@flow.dev").roles("GUIDE")).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void fullLifecycle_complete_thenReview_updatesGuideRating() throws Exception {
        book(TOURIST, LocalDate.now().plusDays(2));
        Booking b = bookings.findAll().get(0);
        Long id = b.getId();
        mvc.perform(post("/guide/bookings/{id}/confirm", id).with(user(GUIDE).roles("GUIDE")).with(csrf()));

        // reviewing before completion is rejected
        mvc.perform(post("/reviews").with(user(TOURIST).roles("TOURIST")).with(csrf())
                        .param("bookingId", id.toString()).param("rating", "5").param("comment", "Too early"))
                .andExpect(status().isOk()).andExpect(view().name("reviews/form"));
        assertThat(reviews.count()).isZero();

        // move the tour into the past so it can be completed
        b.setTourDate(LocalDate.now().minusDays(1));
        mvc.perform(post("/guide/bookings/{id}/complete", id).with(user(GUIDE).roles("GUIDE")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(bookings.findById(id).orElseThrow().getStatus()).isEqualTo(BookingStatus.COMPLETED);

        mvc.perform(post("/reviews").with(user(TOURIST).roles("TOURIST")).with(csrf())
                        .param("bookingId", id.toString()).param("rating", "4").param("comment", "Wonderful guide"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/my/bookings"));
        assertThat(reviews.count()).isEqualTo(1);
        GuideProfile g = guides.findById(guide.getId()).orElseThrow();
        assertThat(g.getReviewCount()).isEqualTo(1);
        assertThat(g.getAverageRating()).isEqualTo(4.0);

        // a second review for the same booking is rejected
        mvc.perform(post("/reviews").with(user(TOURIST).roles("TOURIST")).with(csrf())
                        .param("bookingId", id.toString()).param("rating", "1").param("comment", "Again"))
                .andExpect(status().isOk());
        assertThat(reviews.count()).isEqualTo(1);

        // public detail page shows the review
        mvc.perform(get("/guides/{id}", guide.getId()))
                .andExpect(status().isOk()).andExpect(content().string(org.hamcrest.Matchers.containsString("Wonderful guide")));
    }

    @Test
    void touristCanCancelOwnBooking() throws Exception {
        book(TOURIST, LocalDate.now().plusDays(6));
        Long id = bookings.findAll().get(0).getId();
        mvc.perform(post("/bookings/{id}/cancel", id).with(user(TOURIST).roles("TOURIST")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(bookings.findById(id).orElseThrow().getStatus()).isEqualTo(BookingStatus.CANCELLED);
        // someone else cannot
        mvc.perform(post("/bookings/{id}/cancel", id).with(user(TOURIST2).roles("TOURIST")).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanDeleteReviewAndRatingIsRecomputed() throws Exception {
        book(TOURIST, LocalDate.now().plusDays(2));
        Booking b = bookings.findAll().get(0);
        b.setStatus(BookingStatus.COMPLETED);
        mvc.perform(post("/reviews").with(user(TOURIST).roles("TOURIST")).with(csrf())
                .param("bookingId", b.getId().toString()).param("rating", "5").param("comment", "Great"));
        Review r = reviews.findAll().get(0);
        mvc.perform(post("/admin/reviews/{id}/delete", r.getId()).with(user("admin@x.dev").roles("ADMIN")).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertThat(reviews.count()).isZero();
        assertThat(guides.findById(guide.getId()).orElseThrow().getReviewCount()).isZero();
    }

    @Test
    void guideCanUpdateOwnProfile() throws Exception {
        mvc.perform(post("/guide/profile").with(user(GUIDE).roles("GUIDE")).with(csrf())
                        .param("headline", "Hill country expert").param("bio", "Ten years guiding")
                        .param("region", "Ella").param("languages", "English").param("specialties", "Tea Country")
                        .param("hourlyRate", "42.50").param("yearsExperience", "10"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/guide/dashboard"));
        GuideProfile g = guides.findById(guide.getId()).orElseThrow();
        assertThat(g.getHourlyRate()).isEqualByComparingTo("42.50");
        assertThat(g.getRegion()).isEqualTo("Ella");
    }
}

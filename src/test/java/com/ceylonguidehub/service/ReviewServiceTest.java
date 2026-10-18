package com.ceylonguidehub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ceylonguidehub.dto.ReviewForm;
import com.ceylonguidehub.entity.*;
import com.ceylonguidehub.exception.BusinessRuleException;
import com.ceylonguidehub.repository.ReviewRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {
    @Mock ReviewRepository reviews;
    @Mock BookingService bookingService;
    @Mock GuideService guideService;
    @InjectMocks ReviewService service;

    User tourist;
    GuideProfile guide;

    @BeforeEach
    void setUp() {
        tourist = TestData.user(1, "tourist@test.dev", Role.TOURIST);
        guide = TestData.guide(10, TestData.user(2, "guide@test.dev", Role.GUIDE), "20.00");
    }

    private ReviewForm form() {
        ReviewForm f = new ReviewForm();
        f.setBookingId(5L);
        f.setRating(4);
        f.setComment("  Great day out  ");
        return f;
    }

    @Test
    void create_requiresCompletedBooking() {
        Booking b = TestData.booking(5, guide, tourist, BookingStatus.CONFIRMED, LocalDate.now().minusDays(1));
        when(bookingService.findForTourist(5L, "tourist@test.dev")).thenReturn(b);
        assertThatThrownBy(() -> service.create("tourist@test.dev", form()))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("completed");
        verify(reviews, never()).save(any());
    }

    @Test
    void create_rejectsDuplicateReview() {
        Booking b = TestData.booking(5, guide, tourist, BookingStatus.COMPLETED, LocalDate.now().minusDays(1));
        when(bookingService.findForTourist(5L, "tourist@test.dev")).thenReturn(b);
        when(reviews.existsByBookingId(5L)).thenReturn(true);
        assertThatThrownBy(() -> service.create("tourist@test.dev", form()))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("already");
    }

    @Test
    void create_savesTrimmedCommentAndRefreshesGuideRating() {
        Booking b = TestData.booking(5, guide, tourist, BookingStatus.COMPLETED, LocalDate.now().minusDays(1));
        when(bookingService.findForTourist(5L, "tourist@test.dev")).thenReturn(b);
        when(reviews.existsByBookingId(5L)).thenReturn(false);
        when(reviews.save(any(Review.class))).thenAnswer(i -> i.getArgument(0));

        Review r = service.create("tourist@test.dev", form());

        assertThat(r.getComment()).isEqualTo("Great day out");
        assertThat(r.getRating()).isEqualTo(4);
        assertThat(r.getGuide()).isSameAs(guide);
        verify(guideService).refreshRating(guide);
    }
}

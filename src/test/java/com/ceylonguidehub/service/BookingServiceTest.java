package com.ceylonguidehub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ceylonguidehub.dto.BookingForm;
import com.ceylonguidehub.entity.*;
import com.ceylonguidehub.exception.BusinessRuleException;
import com.ceylonguidehub.repository.BookingRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    @Mock BookingRepository bookings;
    @Mock GuideService guideService;
    @Mock UserService userService;
    @InjectMocks BookingService service;

    User tourist;
    User guideOwner;
    GuideProfile guide;

    @BeforeEach
    void setUp() {
        tourist = TestData.user(1, "tourist@test.dev", Role.TOURIST);
        guideOwner = TestData.user(2, "guide@test.dev", Role.GUIDE);
        guide = TestData.guide(10, guideOwner, "25.00");
    }

    private BookingForm form(LocalDate date) {
        BookingForm f = new BookingForm();
        f.setGuideId(10L);
        f.setTourDate(date);
        f.setDurationHours(4);
        f.setNumberOfPeople(2);
        return f;
    }

    private void stubLookups() {
        when(userService.findByEmail("tourist@test.dev")).thenReturn(tourist);
        when(guideService.findById(10L)).thenReturn(guide);
    }

    @Test
    void create_setsPendingAndComputesTotal() {
        stubLookups();
        when(bookings.existsByGuideIdAndTourDateAndStatusIn(eq(10L), any(), any())).thenReturn(false);
        when(bookings.save(any(Booking.class))).thenAnswer(i -> i.getArgument(0));

        Booking b = service.create("tourist@test.dev", form(LocalDate.now().plusDays(3)));

        assertThat(b.getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(b.getTotalPrice()).isEqualByComparingTo(new BigDecimal("100.00"));
        assertThat(b.getTourist()).isSameAs(tourist);
    }

    @Test
    void create_rejectsDateAlreadyConfirmed() {
        stubLookups();
        when(bookings.existsByGuideIdAndTourDateAndStatusIn(eq(10L), any(), any())).thenReturn(true);

        assertThatThrownBy(() -> service.create("tourist@test.dev", form(LocalDate.now().plusDays(3))))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("already booked");
        verify(bookings, never()).save(any());
    }

    @Test
    void create_rejectsInactiveGuide() {
        guide.setActive(false);
        stubLookups();
        assertThatThrownBy(() -> service.create("tourist@test.dev", form(LocalDate.now().plusDays(3))))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void create_rejectsPastOrTodayDate() {
        stubLookups();
        assertThatThrownBy(() -> service.create("tourist@test.dev", form(LocalDate.now())))
                .isInstanceOf(BusinessRuleException.class).hasMessageContaining("future");
    }

    @Test
    void cancel_byAnotherUserIsDenied() {
        Booking b = TestData.booking(5, guide, tourist, BookingStatus.PENDING, LocalDate.now().plusDays(2));
        when(bookings.findById(5L)).thenReturn(Optional.of(b));
        assertThatThrownBy(() -> service.cancelByTourist(5L, "intruder@test.dev"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void cancel_byOwnerSetsCancelled() {
        Booking b = TestData.booking(5, guide, tourist, BookingStatus.CONFIRMED, LocalDate.now().plusDays(2));
        when(bookings.findById(5L)).thenReturn(Optional.of(b));
        when(bookings.save(b)).thenReturn(b);
        assertThat(service.cancelByTourist(5L, "TOURIST@test.dev").getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    @Test
    void confirm_byOwningGuide() {
        Booking b = TestData.booking(6, guide, tourist, BookingStatus.PENDING, LocalDate.now().plusDays(2));
        when(bookings.findById(6L)).thenReturn(Optional.of(b));
        when(bookings.existsByGuideIdAndTourDateAndStatusIn(eq(10L), any(), any())).thenReturn(false);
        when(bookings.save(b)).thenReturn(b);
        assertThat(service.confirmByGuide(6L, "guide@test.dev").getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    }

    @Test
    void confirm_byDifferentGuideIsDenied() {
        Booking b = TestData.booking(6, guide, tourist, BookingStatus.PENDING, LocalDate.now().plusDays(2));
        when(bookings.findById(6L)).thenReturn(Optional.of(b));
        assertThatThrownBy(() -> service.confirmByGuide(6L, "other.guide@test.dev"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void complete_beforeTourDateIsRejected() {
        Booking b = TestData.booking(7, guide, tourist, BookingStatus.CONFIRMED, LocalDate.now().plusDays(2));
        when(bookings.findById(7L)).thenReturn(Optional.of(b));
        assertThatThrownBy(() -> service.completeByGuide(7L, "guide@test.dev"))
                .isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void complete_afterTourDateSucceeds() {
        Booking b = TestData.booking(7, guide, tourist, BookingStatus.CONFIRMED, LocalDate.now().minusDays(1));
        when(bookings.findById(7L)).thenReturn(Optional.of(b));
        when(bookings.save(b)).thenReturn(b);
        assertThat(service.completeByGuide(7L, "guide@test.dev").getStatus()).isEqualTo(BookingStatus.COMPLETED);
    }
}

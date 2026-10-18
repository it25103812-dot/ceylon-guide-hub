package com.ceylonguidehub.service;

import com.ceylonguidehub.dto.BookingForm;
import com.ceylonguidehub.entity.Booking;
import com.ceylonguidehub.entity.BookingStatus;
import com.ceylonguidehub.entity.GuideProfile;
import com.ceylonguidehub.entity.User;
import com.ceylonguidehub.exception.BusinessRuleException;
import com.ceylonguidehub.exception.ResourceNotFoundException;
import com.ceylonguidehub.repository.BookingRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookingService {
    private final BookingRepository bookings;
    private final GuideService guideService;
    private final UserService userService;

    public BookingService(BookingRepository bookings, GuideService guideService, UserService userService) {
        this.bookings = bookings;
        this.guideService = guideService;
        this.userService = userService;
    }

    public Booking create(String touristEmail, BookingForm form) {
        User tourist = userService.findByEmail(touristEmail);
        GuideProfile guide = guideService.findById(form.getGuideId());
        if (!guide.isActive()) {
            throw new BusinessRuleException("This guide is not currently accepting bookings.");
        }
        if (guide.getUser().getId().equals(tourist.getId())) {
            throw new BusinessRuleException("You cannot book yourself.");
        }
        if (!form.getTourDate().isAfter(LocalDate.now())) {
            throw new BusinessRuleException("Tour date must be in the future.");
        }
        if (bookings.existsByGuideIdAndTourDateAndStatusIn(guide.getId(), form.getTourDate(),
                Set.of(BookingStatus.CONFIRMED))) {
            throw new BusinessRuleException("This guide is already booked on that date. Please choose another day.");
        }
        Booking b = new Booking();
        b.setGuide(guide);
        b.setTourist(tourist);
        b.setTourDate(form.getTourDate());
        b.setDurationHours(form.getDurationHours());
        b.setNumberOfPeople(form.getNumberOfPeople());
        b.setMeetingPoint(form.getMeetingPoint());
        b.setNotes(form.getNotes());
        b.setStatus(BookingStatus.PENDING);
        b.setTotalPrice(guide.getHourlyRate().multiply(BigDecimal.valueOf(form.getDurationHours())));
        return bookings.save(b);
    }

    @Transactional(readOnly = true)
    public Booking findById(Long id) {
        return bookings.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public List<Booking> forTourist(String email) {
        return bookings.findByTouristIdOrderByTourDateDesc(userService.findByEmail(email).getId());
    }

    @Transactional(readOnly = true)
    public List<Booking> forGuide(String email) {
        return bookings.findByGuideIdOrderByTourDateDesc(guideService.findByUserEmail(email).getId());
    }

    @Transactional(readOnly = true)
    public List<Booking> findAll() { return bookings.findAllByOrderByCreatedAtDesc(); }

    @Transactional(readOnly = true)
    public Booking findForTourist(Long id, String email) {
        Booking b = findById(id);
        if (!b.getTourist().getEmail().equalsIgnoreCase(email)) {
            throw new AccessDeniedException("Not your booking");
        }
        return b;
    }

    public Booking cancelByTourist(Long id, String email) {
        Booking b = findForTourist(id, email);
        if (b.getStatus() != BookingStatus.PENDING && b.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessRuleException("Only pending or confirmed bookings can be cancelled.");
        }
        b.setStatus(BookingStatus.CANCELLED);
        return bookings.save(b);
    }

    public Booking confirmByGuide(Long id, String guideEmail) {
        Booking b = ownedByGuide(id, guideEmail);
        if (b.getStatus() != BookingStatus.PENDING) {
            throw new BusinessRuleException("Only pending bookings can be confirmed.");
        }
        if (bookings.existsByGuideIdAndTourDateAndStatusIn(b.getGuide().getId(), b.getTourDate(),
                Set.of(BookingStatus.CONFIRMED))) {
            throw new BusinessRuleException("You already have a confirmed booking on that date.");
        }
        b.setStatus(BookingStatus.CONFIRMED);
        return bookings.save(b);
    }

    public Booking rejectByGuide(Long id, String guideEmail) {
        Booking b = ownedByGuide(id, guideEmail);
        if (b.getStatus() != BookingStatus.PENDING) {
            throw new BusinessRuleException("Only pending bookings can be rejected.");
        }
        b.setStatus(BookingStatus.REJECTED);
        return bookings.save(b);
    }

    public Booking completeByGuide(Long id, String guideEmail) {
        Booking b = ownedByGuide(id, guideEmail);
        if (b.getStatus() != BookingStatus.CONFIRMED) {
            throw new BusinessRuleException("Only confirmed bookings can be completed.");
        }
        if (b.getTourDate().isAfter(LocalDate.now())) {
            throw new BusinessRuleException("A tour cannot be completed before its date.");
        }
        b.setStatus(BookingStatus.COMPLETED);
        return bookings.save(b);
    }

    private Booking ownedByGuide(Long id, String guideEmail) {
        Booking b = findById(id);
        if (!b.getGuide().getUser().getEmail().equalsIgnoreCase(guideEmail)) {
            throw new AccessDeniedException("Not your booking");
        }
        return b;
    }

    /** Admin: set any status. */
    public Booking adminSetStatus(Long id, BookingStatus status) {
        Booking b = findById(id);
        b.setStatus(status);
        return bookings.save(b);
    }

    public void adminDelete(Long id) {
        Booking b = findById(id);
        GuideProfile guide = b.getGuide();
        bookings.delete(b);
        bookings.flush();
        guideService.refreshRating(guide);
    }
}

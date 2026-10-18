package com.ceylonguidehub.service;

import com.ceylonguidehub.dto.ReviewForm;
import com.ceylonguidehub.entity.Booking;
import com.ceylonguidehub.entity.BookingStatus;
import com.ceylonguidehub.entity.GuideProfile;
import com.ceylonguidehub.entity.Review;
import com.ceylonguidehub.exception.BusinessRuleException;
import com.ceylonguidehub.exception.ResourceNotFoundException;
import com.ceylonguidehub.repository.ReviewRepository;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ReviewService {
    private final ReviewRepository reviews;
    private final BookingService bookingService;
    private final GuideService guideService;

    public ReviewService(ReviewRepository reviews, BookingService bookingService, GuideService guideService) {
        this.reviews = reviews;
        this.bookingService = bookingService;
        this.guideService = guideService;
    }

    public Review create(String touristEmail, ReviewForm form) {
        Booking booking = bookingService.findForTourist(form.getBookingId(), touristEmail);
        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new BusinessRuleException("You can only review completed tours.");
        }
        if (reviews.existsByBookingId(booking.getId())) {
            throw new BusinessRuleException("You have already reviewed this tour.");
        }
        Review r = new Review();
        r.setBooking(booking);
        r.setGuide(booking.getGuide());
        r.setTourist(booking.getTourist());
        r.setRating(form.getRating());
        r.setComment(form.getComment().trim());
        r = reviews.save(r);
        guideService.refreshRating(booking.getGuide());
        return r;
    }

    @Transactional(readOnly = true)
    public Review findById(Long id) {
        return reviews.findById(id).orElseThrow(() -> new ResourceNotFoundException("Review " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public Review findOwned(Long id, String touristEmail) {
        Review r = findById(id);
        if (!r.getTourist().getEmail().equalsIgnoreCase(touristEmail)) {
            throw new AccessDeniedException("Not your review");
        }
        return r;
    }

    @Transactional(readOnly = true)
    public List<Review> forGuide(Long guideId) { return reviews.findByGuideIdOrderByCreatedAtDesc(guideId); }

    @Transactional(readOnly = true)
    public List<Review> findAll() { return reviews.findAllByOrderByCreatedAtDesc(); }

    @Transactional(readOnly = true)
    public List<Review> forTourist(String email) { return reviews.findByTouristEmailIgnoreCaseOrderByCreatedAtDesc(email); }

    @Transactional(readOnly = true)
    public boolean existsForBooking(Long bookingId) { return reviews.existsByBookingId(bookingId); }

    public Review update(Long id, String touristEmail, ReviewForm form) {
        Review r = findOwned(id, touristEmail);
        r.setRating(form.getRating());
        r.setComment(form.getComment().trim());
        r = reviews.save(r);
        guideService.refreshRating(r.getGuide());
        return r;
    }

    public void deleteOwned(Long id, String touristEmail) {
        Review r = findOwned(id, touristEmail);
        removeAndRefresh(r);
    }

    public void adminDelete(Long id) {
        removeAndRefresh(findById(id));
    }

    private void removeAndRefresh(Review r) {
        GuideProfile guide = r.getGuide();
        reviews.delete(r);
        reviews.flush();
        guideService.refreshRating(guide);
    }
}

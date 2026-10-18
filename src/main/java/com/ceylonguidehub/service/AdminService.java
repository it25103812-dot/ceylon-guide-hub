package com.ceylonguidehub.service;

import com.ceylonguidehub.dto.DashboardStats;
import com.ceylonguidehub.entity.Booking;
import com.ceylonguidehub.entity.BookingStatus;
import com.ceylonguidehub.entity.Role;
import com.ceylonguidehub.repository.BookingRepository;
import com.ceylonguidehub.repository.GuideProfileRepository;
import com.ceylonguidehub.repository.ReviewRepository;
import com.ceylonguidehub.repository.UserRepository;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdminService {
    private final UserRepository users;
    private final GuideProfileRepository guides;
    private final BookingRepository bookings;
    private final ReviewRepository reviews;

    public AdminService(UserRepository users, GuideProfileRepository guides,
                        BookingRepository bookings, ReviewRepository reviews) {
        this.users = users;
        this.guides = guides;
        this.bookings = bookings;
        this.reviews = reviews;
    }

    public DashboardStats stats() {
        return new DashboardStats(
                users.count(),
                users.countByRole(Role.TOURIST),
                users.countByRole(Role.GUIDE),
                guides.countByVerified(false),
                bookings.countByStatus(BookingStatus.PENDING),
                bookings.countByStatus(BookingStatus.CONFIRMED),
                bookings.countByStatus(BookingStatus.COMPLETED),
                reviews.count(),
                bookings.sumRevenue(Set.of(BookingStatus.CONFIRMED, BookingStatus.COMPLETED)));
    }

    public List<Booking> recentBookings() { return bookings.findTop5ByOrderByCreatedAtDesc(); }
}

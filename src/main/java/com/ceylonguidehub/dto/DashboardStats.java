package com.ceylonguidehub.dto;

import java.math.BigDecimal;

public record DashboardStats(long totalUsers, long tourists, long guides, long unverifiedGuides,
                             long pendingBookings, long confirmedBookings, long completedBookings,
                             long totalReviews, BigDecimal revenue) { }

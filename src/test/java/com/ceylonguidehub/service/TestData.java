package com.ceylonguidehub.service;

import com.ceylonguidehub.entity.*;
import java.math.BigDecimal;

final class TestData {
    private TestData() { }

    static User user(long id, String email, Role role) {
        User u = new User();
        u.setId(id);
        u.setEmail(email);
        u.setFullName("User " + id);
        u.setPassword("x");
        u.setRole(role);
        return u;
    }

    static GuideProfile guide(long id, User owner, String rate) {
        GuideProfile g = new GuideProfile();
        g.setId(id);
        g.setUser(owner);
        g.setHourlyRate(new BigDecimal(rate));
        g.setActive(true);
        return g;
    }

    static Booking booking(long id, GuideProfile g, User tourist, BookingStatus status, java.time.LocalDate date) {
        Booking b = new Booking();
        b.setId(id);
        b.setGuide(g);
        b.setTourist(tourist);
        b.setStatus(status);
        b.setTourDate(date);
        b.setDurationHours(2);
        b.setNumberOfPeople(1);
        b.setTotalPrice(BigDecimal.TEN);
        return b;
    }
}

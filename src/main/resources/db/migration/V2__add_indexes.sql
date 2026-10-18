CREATE INDEX idx_guide_region       ON guide_profiles (region);
CREATE INDEX idx_guide_active       ON guide_profiles (active);
CREATE INDEX idx_booking_guide_date ON bookings (guide_id, tour_date);
CREATE INDEX idx_booking_tourist    ON bookings (tourist_id);
CREATE INDEX idx_booking_status     ON bookings (status);
CREATE INDEX idx_review_guide       ON reviews (guide_id);

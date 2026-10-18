package com.ceylonguidehub.repository;

import com.ceylonguidehub.entity.Review;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByGuideIdOrderByCreatedAtDesc(Long guideId);
    List<Review> findAllByOrderByCreatedAtDesc();
    List<Review> findByTouristIdOrderByCreatedAtDesc(Long touristId);
    List<Review> findByTouristEmailIgnoreCaseOrderByCreatedAtDesc(String email);
    Optional<Review> findByBookingId(Long bookingId);
    boolean existsByBookingId(Long bookingId);
    long countByGuideId(Long guideId);

    @Query("select coalesce(avg(r.rating), 0) from Review r where r.guide.id = :guideId")
    Double averageRatingForGuide(@Param("guideId") Long guideId);
}

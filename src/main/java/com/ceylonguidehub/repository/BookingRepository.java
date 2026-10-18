package com.ceylonguidehub.repository;

import com.ceylonguidehub.entity.Booking;
import com.ceylonguidehub.entity.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByTouristIdOrderByTourDateDesc(Long touristId);
    List<Booking> findByGuideIdOrderByTourDateDesc(Long guideId);
    List<Booking> findAllByOrderByCreatedAtDesc();
    List<Booking> findTop5ByOrderByCreatedAtDesc();
    long countByStatus(BookingStatus status);
    boolean existsByGuideIdAndTourDateAndStatusIn(Long guideId, LocalDate tourDate, Collection<BookingStatus> statuses);

    @Query("select coalesce(sum(b.totalPrice), 0) from Booking b where b.status in :statuses")
    BigDecimal sumRevenue(@Param("statuses") Collection<BookingStatus> statuses);
}

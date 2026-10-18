package com.ceylonguidehub.repository;

import com.ceylonguidehub.entity.GuideProfile;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GuideProfileRepository extends JpaRepository<GuideProfile, Long> {

    Optional<GuideProfile> findByUserId(Long userId);

    Optional<GuideProfile> findByUserEmailIgnoreCase(String email);

    long countByVerified(boolean verified);

    List<GuideProfile> findTop3ByActiveTrueAndVerifiedTrueOrderByAverageRatingDescReviewCountDesc();

    @Query("""
            select g from GuideProfile g
            where g.active = true
              and (:region is null or lower(g.region) = lower(:region))
              and (:language is null or lower(g.languages) like lower(concat('%', :language, '%')))
              and (:specialty is null or lower(g.specialties) like lower(concat('%', :specialty, '%')))
              and (:maxRate is null or g.hourlyRate <= :maxRate)
              and (:minRating is null or g.averageRating >= :minRating)
              and (:verifiedOnly = false or g.verified = true)
              and (:keyword is null
                   or lower(g.user.fullName) like lower(concat('%', :keyword, '%'))
                   or lower(g.headline) like lower(concat('%', :keyword, '%'))
                   or lower(g.bio) like lower(concat('%', :keyword, '%')))
            """)
    Page<GuideProfile> search(@Param("keyword") String keyword,
                              @Param("region") String region,
                              @Param("language") String language,
                              @Param("specialty") String specialty,
                              @Param("maxRate") BigDecimal maxRate,
                              @Param("minRating") Double minRating,
                              @Param("verifiedOnly") boolean verifiedOnly,
                              Pageable pageable);
}

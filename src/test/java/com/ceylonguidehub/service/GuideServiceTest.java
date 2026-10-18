package com.ceylonguidehub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.ceylonguidehub.entity.GuideProfile;
import com.ceylonguidehub.entity.Role;
import com.ceylonguidehub.repository.GuideProfileRepository;
import com.ceylonguidehub.repository.ReviewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GuideServiceTest {
    @Mock GuideProfileRepository guides;
    @Mock ReviewRepository reviews;
    @InjectMocks GuideService service;

    private GuideProfile guide() {
        return TestData.guide(10, TestData.user(2, "g@test.dev", Role.GUIDE), "20.00");
    }

    @Test
    void refreshRating_roundsToOneDecimal() {
        GuideProfile g = guide();
        when(reviews.countByGuideId(10L)).thenReturn(3L);
        when(reviews.averageRatingForGuide(10L)).thenReturn(4.3333);
        service.refreshRating(g);
        assertThat(g.getReviewCount()).isEqualTo(3);
        assertThat(g.getAverageRating()).isEqualTo(4.3);
    }

    @Test
    void refreshRating_withNoReviewsIsZero() {
        GuideProfile g = guide();
        g.setAverageRating(5);
        when(reviews.countByGuideId(10L)).thenReturn(0L);
        when(reviews.averageRatingForGuide(10L)).thenReturn(0.0);
        service.refreshRating(g);
        assertThat(g.getReviewCount()).isZero();
        assertThat(g.getAverageRating()).isZero();
    }

    @Test
    void blankToNull_normalisesFilters() {
        assertThat(GuideService.blankToNull("  ")).isNull();
        assertThat(GuideService.blankToNull(null)).isNull();
        assertThat(GuideService.blankToNull(" Ella ")).isEqualTo("Ella");
    }
}

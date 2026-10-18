package com.ceylonguidehub.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.ceylonguidehub.entity.GuideProfile;
import com.ceylonguidehub.entity.Role;
import com.ceylonguidehub.entity.User;
import com.ceylonguidehub.repository.GuideProfileRepository;
import com.ceylonguidehub.repository.UserRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
class GuideRepositoryIT {
    @Autowired UserRepository users;
    @Autowired GuideProfileRepository guides;

    @BeforeEach
    void data() {
        make("a@t.dev", "Asha Perera", "Ella", "English, Sinhala", "Hiking & Adventure", "20.00", 4.5, true, true);
        make("b@t.dev", "Bruno Silva", "Galle", "English, German", "Cultural Heritage", "35.00", 3.0, false, true);
        make("c@t.dev", "Chamari Jay", "Ella", "English, Tamil", "Tea Country", "50.00", 5.0, true, true);
        make("d@t.dev", "Hidden Guide", "Ella", "English", "Tea Country", "10.00", 5.0, true, false);
    }

    private void make(String email, String name, String region, String langs, String spec, String rate,
                      double rating, boolean verified, boolean active) {
        User u = new User();
        u.setEmail(email);
        u.setFullName(name);
        u.setPassword("x");
        u.setRole(Role.GUIDE);
        u = users.save(u);
        GuideProfile g = new GuideProfile();
        g.setUser(u);
        g.setHeadline(name + " headline");
        g.setBio("bio");
        g.setRegion(region);
        g.setLanguages(langs);
        g.setSpecialties(spec);
        g.setHourlyRate(new BigDecimal(rate));
        g.setAverageRating(rating);
        g.setVerified(verified);
        g.setActive(active);
        guides.save(g);
    }

    private Page<GuideProfile> search(String kw, String region, String lang, String spec, BigDecimal max, Double min, boolean ver) {
        return guides.search(kw, region, lang, spec, max, min, ver,
                PageRequest.of(0, 10, Sort.by("averageRating").descending()));
    }

    @Test
    void noFiltersReturnsOnlyActiveGuides_sortedByRating() {
        Page<GuideProfile> p = search(null, null, null, null, null, null, false);
        assertThat(p.getContent()).extracting(g -> g.getUser().getFullName())
                .containsExactly("Chamari Jay", "Asha Perera", "Bruno Silva");
    }

    @Test
    void filtersByRegionCaseInsensitive() {
        assertThat(search(null, "ella", null, null, null, null, false).getTotalElements()).isEqualTo(2);
    }

    @Test
    void filtersByLanguageSpecialtyAndPrice() {
        assertThat(search(null, null, "german", null, null, null, false).getContent()).hasSize(1);
        assertThat(search(null, null, null, "tea", null, null, false).getContent()).hasSize(1);
        assertThat(search(null, null, null, null, new BigDecimal("30"), null, false).getContent()).hasSize(1);
    }

    @Test
    void filtersByMinRatingVerifiedAndKeyword() {
        assertThat(search(null, null, null, null, null, 4.0, false).getTotalElements()).isEqualTo(2);
        assertThat(search(null, null, null, null, null, null, true).getTotalElements()).isEqualTo(2);
        assertThat(search("bruno", null, null, null, null, null, false).getContent()).hasSize(1);
    }
}

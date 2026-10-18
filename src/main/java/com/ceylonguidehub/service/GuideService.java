package com.ceylonguidehub.service;

import com.ceylonguidehub.dto.GuideForm;
import com.ceylonguidehub.dto.GuideSearchCriteria;
import com.ceylonguidehub.entity.GuideProfile;
import com.ceylonguidehub.exception.BusinessRuleException;
import com.ceylonguidehub.exception.ResourceNotFoundException;
import com.ceylonguidehub.repository.GuideProfileRepository;
import com.ceylonguidehub.repository.ReviewRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GuideService {
    public static final int PAGE_SIZE = 6;

    private final GuideProfileRepository guides;
    private final ReviewRepository reviews;

    public GuideService(GuideProfileRepository guides, ReviewRepository reviews) {
        this.guides = guides;
        this.reviews = reviews;
    }

    @Transactional(readOnly = true)
    public Page<GuideProfile> search(GuideSearchCriteria c) {
        Sort sort = switch (c.getSort() == null ? "" : c.getSort()) {
            case "priceAsc" -> Sort.by("hourlyRate").ascending();
            case "priceDesc" -> Sort.by("hourlyRate").descending();
            case "experience" -> Sort.by("yearsExperience").descending();
            default -> Sort.by("averageRating").descending().and(Sort.by("reviewCount").descending());
        };
        return guides.search(blankToNull(c.getKeyword()), blankToNull(c.getRegion()),
                blankToNull(c.getLanguage()), blankToNull(c.getSpecialty()),
                c.getMaxRate(), c.getMinRating(), c.isVerifiedOnly(),
                PageRequest.of(Math.max(0, c.getPage()), PAGE_SIZE, sort));
    }

    @Transactional(readOnly = true)
    public List<GuideProfile> featured() {
        return guides.findTop3ByActiveTrueAndVerifiedTrueOrderByAverageRatingDescReviewCountDesc();
    }

    @Transactional(readOnly = true)
    public List<GuideProfile> findAll() { return guides.findAll(); }

    @Transactional(readOnly = true)
    public GuideProfile findById(Long id) {
        return guides.findById(id).orElseThrow(() -> new ResourceNotFoundException("Guide " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public GuideProfile findByUserEmail(String email) {
        return guides.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Guide profile not found"));
    }

    public GuideProfile update(Long guideId, GuideForm f) {
        GuideProfile g = findById(guideId);
        g.setHeadline(f.getHeadline().trim());
        g.setBio(f.getBio().trim());
        g.setRegion(f.getRegion().trim());
        g.setLanguages(f.getLanguages().trim());
        g.setSpecialties(f.getSpecialties().trim());
        g.setHourlyRate(f.getHourlyRate());
        g.setYearsExperience(f.getYearsExperience());
        g.setPhone(blankToNull(f.getPhone()));
        return guides.save(g);
    }

    public void setVerified(Long guideId, boolean verified) {
        GuideProfile g = findById(guideId);
        g.setVerified(verified);
        guides.save(g);
    }

    public void setActive(Long guideId, boolean active) {
        GuideProfile g = findById(guideId);
        g.setActive(active);
        guides.save(g);
    }

    public void delete(Long guideId) {
        GuideProfile g = findById(guideId);
        try {
            guides.delete(g);
            guides.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessRuleException("This guide has bookings and cannot be deleted. Deactivate the profile instead.");
        }
    }

    /** Recomputes the denormalised rating columns after a review is added, changed or removed. */
    public void refreshRating(GuideProfile g) {
        long count = reviews.countByGuideId(g.getId());
        Double avg = reviews.averageRatingForGuide(g.getId());
        g.setReviewCount((int) count);
        g.setAverageRating(count == 0 || avg == null ? 0 : Math.round(avg * 10.0) / 10.0);
        guides.save(g);
    }

    static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}

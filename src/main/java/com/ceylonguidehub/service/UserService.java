package com.ceylonguidehub.service;

import com.ceylonguidehub.dto.RegisterForm;
import com.ceylonguidehub.dto.UserEditForm;
import com.ceylonguidehub.entity.GuideProfile;
import com.ceylonguidehub.entity.Role;
import com.ceylonguidehub.entity.User;
import com.ceylonguidehub.exception.BusinessRuleException;
import com.ceylonguidehub.exception.ResourceNotFoundException;
import com.ceylonguidehub.repository.GuideProfileRepository;
import com.ceylonguidehub.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {
    private final UserRepository users;
    private final GuideProfileRepository guides;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, GuideProfileRepository guides, PasswordEncoder encoder) {
        this.users = users;
        this.guides = guides;
        this.encoder = encoder;
    }

    /** Public self-registration: only TOURIST or GUIDE allowed. */
    public User register(RegisterForm form) {
        if (form.getRole() == null || form.getRole() == Role.ADMIN) {
            form.setRole(Role.TOURIST);
        }
        return create(form);
    }

    /** Used by admin screens and tests; any role allowed. */
    public User create(RegisterForm form) {
        String email = form.getEmail().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw new BusinessRuleException("An account with this email already exists.");
        }
        User u = new User();
        u.setFullName(form.getFullName().trim());
        u.setEmail(email);
        u.setPassword(encoder.encode(form.getPassword()));
        u.setRole(form.getRole() == null ? Role.TOURIST : form.getRole());
        u = users.save(u);
        if (u.getRole() == Role.GUIDE) {
            createBlankGuideProfile(u);
        }
        return u;
    }

    private void createBlankGuideProfile(User u) {
        GuideProfile g = new GuideProfile();
        g.setUser(u);
        g.setHeadline("New guide on Ceylon Guide Hub");
        g.setBio("Please complete your profile.");
        g.setRegion("Colombo");
        g.setLanguages("English");
        g.setSpecialties("Cultural Heritage");
        g.setHourlyRate(new BigDecimal("20.00"));
        guides.save(g);
    }

    @Transactional(readOnly = true)
    public List<User> findAll() { return users.findAll(); }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return users.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User update(Long id, UserEditForm form) {
        User u = findById(id);
        boolean hadGuideRole = u.getRole() == Role.GUIDE;
        u.setFullName(form.getFullName().trim());
        u.setRole(form.getRole());
        u.setEnabled(form.isEnabled());
        if (form.getNewPassword() != null && !form.getNewPassword().isBlank()) {
            if (form.getNewPassword().length() < 8) {
                throw new BusinessRuleException("New password must be at least 8 characters.");
            }
            u.setPassword(encoder.encode(form.getNewPassword()));
        }
        u = users.save(u);
        if (!hadGuideRole && u.getRole() == Role.GUIDE && guides.findByUserId(u.getId()).isEmpty()) {
            createBlankGuideProfile(u);
        }
        return u;
    }

    public void delete(Long id, String currentAdminEmail) {
        User u = findById(id);
        if (u.getEmail().equalsIgnoreCase(currentAdminEmail)) {
            throw new BusinessRuleException("You cannot delete your own account.");
        }
        try {
            users.delete(u);
            users.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessRuleException("This user has bookings or reviews and cannot be deleted. Disable the account instead.");
        }
    }
}

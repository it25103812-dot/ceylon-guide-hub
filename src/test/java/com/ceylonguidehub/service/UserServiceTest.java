package com.ceylonguidehub.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ceylonguidehub.dto.RegisterForm;
import com.ceylonguidehub.entity.GuideProfile;
import com.ceylonguidehub.entity.Role;
import com.ceylonguidehub.entity.User;
import com.ceylonguidehub.exception.BusinessRuleException;
import com.ceylonguidehub.repository.GuideProfileRepository;
import com.ceylonguidehub.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository users;
    @Mock GuideProfileRepository guides;
    @Mock PasswordEncoder encoder;
    @InjectMocks UserService service;

    private RegisterForm form(Role role) {
        RegisterForm f = new RegisterForm();
        f.setFullName(" Ann Lee ");
        f.setEmail(" Ann@Example.TEST ");
        f.setPassword("secret123");
        f.setRole(role);
        return f;
    }

    @Test
    void register_neverAllowsAdminRole_andHashesPassword() {
        when(users.existsByEmailIgnoreCase("ann@example.test")).thenReturn(false);
        when(encoder.encode("secret123")).thenReturn("HASH");
        when(users.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User u = service.register(form(Role.ADMIN));

        assertThat(u.getRole()).isEqualTo(Role.TOURIST);
        assertThat(u.getPassword()).isEqualTo("HASH");
        assertThat(u.getEmail()).isEqualTo("ann@example.test");
        assertThat(u.getFullName()).isEqualTo("Ann Lee");
        verify(guides, never()).save(any());
    }

    @Test
    void register_guideGetsStarterProfile() {
        when(users.existsByEmailIgnoreCase("ann@example.test")).thenReturn(false);
        when(encoder.encode("secret123")).thenReturn("HASH");
        when(users.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        service.register(form(Role.GUIDE));

        verify(guides).save(any(GuideProfile.class));
    }

    @Test
    void register_duplicateEmailRejected() {
        when(users.existsByEmailIgnoreCase("ann@example.test")).thenReturn(true);
        assertThatThrownBy(() -> service.register(form(Role.TOURIST)))
                .isInstanceOf(BusinessRuleException.class);
        verify(users, never()).save(any());
    }

    @Test
    void delete_ownAccountRefused() {
        User admin = TestData.user(1, "admin@test.dev", Role.ADMIN);
        when(users.findById(1L)).thenReturn(java.util.Optional.of(admin));
        assertThatThrownBy(() -> service.delete(1L, "ADMIN@test.dev"))
                .isInstanceOf(BusinessRuleException.class);
        verify(users, never()).delete(any());
    }
}

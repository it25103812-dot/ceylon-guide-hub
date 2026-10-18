package com.ceylonguidehub.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.ceylonguidehub.dto.RegisterForm;
import com.ceylonguidehub.entity.Role;
import com.ceylonguidehub.entity.User;
import com.ceylonguidehub.repository.UserRepository;
import com.ceylonguidehub.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIT {
    @Autowired MockMvc mvc;
    @Autowired UserService userService;
    @Autowired UserRepository users;

    @Test
    void publicPagesAreAccessibleAnonymously() throws Exception {
        for (String path : new String[]{"/", "/guides", "/login", "/register"}) {
            mvc.perform(get(path)).andExpect(status().isOk());
        }
    }

    @Test
    void adminAreaRedirectsAnonymousToLogin() throws Exception {
        mvc.perform(get("/admin")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void touristCannotOpenAdminOrGuideAreas() throws Exception {
        mvc.perform(get("/admin").with(user("t@test.dev").roles("TOURIST"))).andExpect(status().isForbidden());
        mvc.perform(get("/guide/dashboard").with(user("t@test.dev").roles("TOURIST"))).andExpect(status().isForbidden());
    }

    @Test
    void guideCannotBookAsTourist() throws Exception {
        mvc.perform(get("/my/bookings").with(user("g@test.dev").roles("GUIDE"))).andExpect(status().isForbidden());
    }

    @Test
    void adminCanOpenDashboardAndLists() throws Exception {
        for (String path : new String[]{"/admin", "/admin/users", "/admin/guides", "/admin/bookings", "/admin/reviews", "/admin/users/new"}) {
            mvc.perform(get(path).with(user("admin@test.dev").roles("ADMIN"))).andExpect(status().isOk());
        }
    }

    @Test
    void postWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/register").param("fullName", "A").param("email", "a@b.dev").param("password", "password1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrationCreatesUserWithHashedPassword() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "New Traveller").param("email", "new@test.dev")
                        .param("password", "password1").param("role", "TOURIST"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        User u = users.findByEmailIgnoreCase("new@test.dev").orElseThrow();
        assertThat(u.getRole()).isEqualTo(Role.TOURIST);
        assertThat(u.getPassword()).startsWith("$2").isNotEqualTo("password1");
    }

    @Test
    void registrationCannotCreateAdmin() throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("fullName", "Sneaky").param("email", "sneaky@test.dev")
                .param("password", "password1").param("role", "ADMIN"));
        assertThat(users.findByEmailIgnoreCase("sneaky@test.dev").orElseThrow().getRole()).isEqualTo(Role.TOURIST);
    }

    @Test
    void registrationValidationErrorsRedisplayForm() throws Exception {
        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "").param("email", "not-an-email").param("password", "short"))
                .andExpect(status().isOk()).andExpect(view().name("auth/register"))
                .andExpect(model().attributeHasFieldErrors("form", "fullName", "email", "password"));
    }

    @Test
    void duplicateEmailIsRejected() throws Exception {
        RegisterForm f = new RegisterForm();
        f.setFullName("First");
        f.setEmail("dup@test.dev");
        f.setPassword("password1");
        userService.register(f);
        mvc.perform(post("/register").with(csrf())
                        .param("fullName", "Second").param("email", "dup@test.dev").param("password", "password1"))
                .andExpect(status().isOk()).andExpect(model().attributeHasFieldErrors("form", "email"));
    }

    @Test
    void formLoginRedirectsByRole() throws Exception {
        RegisterForm f = new RegisterForm();
        f.setFullName("Login Tourist");
        f.setEmail("login@test.dev");
        f.setPassword("password1");
        userService.register(f);
        mvc.perform(formLogin("/login").user("login@test.dev").password("password1"))
                .andExpect(authenticated()).andExpect(redirectedUrl("/my/bookings"));
        mvc.perform(formLogin("/login").user("login@test.dev").password("wrong"))
                .andExpect(redirectedUrl("/login?error"));
    }
}

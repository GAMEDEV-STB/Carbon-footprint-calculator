package com.simnarachel.ecometer;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Controller
public class AccountController {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AccountController(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registrationForm(Model model) {
        model.addAttribute("registrationForm", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegistrationForm registrationForm,
                           BindingResult bindingResult) {
        String normalizedUsername = registrationForm.getUsername() == null
                ? "" : registrationForm.getUsername().trim().toLowerCase(Locale.ROOT);
        if (!bindingResult.hasFieldErrors("username") && users.existsByUsernameIgnoreCase(normalizedUsername)) {
            bindingResult.rejectValue("username", "username.duplicate", "That username is already in use.");
        }
        if (registrationForm.getPassword() != null && registrationForm.getConfirmation() != null
                && !registrationForm.getPassword().equals(registrationForm.getConfirmation())) {
            bindingResult.rejectValue("confirmation", "password.mismatch", "The passwords do not match.");
        }
        if (registrationForm.getPassword() != null
                && registrationForm.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            bindingResult.rejectValue("password", "password.tooLong", "Use a password of at most 72 UTF-8 bytes.");
        }
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            users.saveAndFlush(new AppUser(normalizedUsername,
                    passwordEncoder.encode(registrationForm.getPassword())));
        } catch (DataIntegrityViolationException ex) {
            bindingResult.rejectValue("username", "username.duplicate", "That username is already in use.");
            return "register";
        }
        return "redirect:/login?registered";
    }

    public static class RegistrationForm {
        @NotBlank
        @Size(min = 3, max = 32)
        @Pattern(regexp = "[A-Za-z0-9_.-]+", message = "Use letters, numbers, dots, underscores, or hyphens.")
        private String username;

        @NotBlank
        @Size(min = 12, max = 72, message = "Use 12 to 72 characters.")
        private String password;

        @NotBlank
        private String confirmation;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getConfirmation() { return confirmation; }
        public void setConfirmation(String confirmation) { this.confirmation = confirmation; }
    }
}

package com.gravity.ecart.service;

import com.gravity.ecart.dto.RegisterForm;
import com.gravity.ecart.entity.User;
import com.gravity.ecart.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<User> findByEmail(String email) {
        if (email == null || email.isBlank()) {
            return Optional.empty();
        }
        return userRepository.findByEmailIgnoreCase(email.trim());
    }

    @Transactional
    public User register(RegisterForm form) {
        String fullName = safeTrim(form.getFullName());
        String email = safeTrim(form.getEmail()).toLowerCase();
        String phone = safeTrim(form.getPhone());
        String password = form.getPassword() == null ? "" : form.getPassword();
        String confirm = form.getConfirmPassword() == null ? "" : form.getConfirmPassword();

        if (fullName.length() < 2) {
            throw new IllegalArgumentException("Please enter your full name (at least 2 characters).");
        }
        if (email.isEmpty() || !email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("An account with this email already exists. Please sign in.");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (!password.equals(confirm)) {
            throw new IllegalArgumentException("Password and confirm password do not match.");
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("ROLE_USER");
        user.setAddress(safeTrim(form.getAddress()));
        user.setCity(safeTrim(form.getCity()));
        user.setState(safeTrim(form.getState()));
        user.setPincode(safeTrim(form.getPincode()));
        return userRepository.save(user);
    }

    @Transactional
    public User updateProfile(User user, String fullName, String phone,
                              String address, String city, String state, String pincode) {
        String name = safeTrim(fullName);
        if (name.length() < 2) {
            throw new IllegalArgumentException("Full name must be at least 2 characters.");
        }
        user.setFullName(name);
        user.setPhone(safeTrim(phone));
        user.setAddress(safeTrim(address));
        user.setCity(safeTrim(city));
        user.setState(safeTrim(state));
        user.setPincode(safeTrim(pincode));
        return userRepository.save(user);
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }
}

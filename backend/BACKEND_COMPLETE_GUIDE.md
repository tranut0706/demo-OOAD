# 🔐 SPRING BOOT SECURITY & CONFIGURATION

## 1. File: backend/src/main/java/com/ooad/config/ApplicationConfig.java

```java
package com.ooad.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class ApplicationConfig {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
```

## 2. File: backend/src/main/java/com/ooad/config/SecurityConfig.java

```java
package com.ooad.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/**").permitAll()
                .anyRequest().permitAll()
            );
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:3000", "http://localhost:5173"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```

## 3. DTOs - DTO Classes

### File: backend/src/main/java/com/ooad/dto/UserDTO.java

```java
package com.ooad.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
    private Long userId;
    private String username;
    private String name;
    private String email;
    private String phoneNumber;
    private Boolean notificationEnabled;
}
```

### File: backend/src/main/java/com/ooad/dto/ReminderDTO.java

```java
package com.ooad.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReminderDTO {
    private Long reminderId;
    private String reminderDateTime;
    private String type; // FIVE_MIN, FIFTEEN_MIN, THIRTY_MIN, ONE_HOUR, ONE_DAY
    private Boolean isNotified;
    private Long appointmentId;
}
```

---

## 4. Services - Business Logic

### File: backend/src/main/java/com/ooad/service/ReminderService.java

```java
package com.ooad.service;

import com.ooad.dto.ReminderDTO;
import com.ooad.entity.Appointment;
import com.ooad.entity.Reminder;
import com.ooad.entity.Reminder.ReminderType;
import com.ooad.repository.AppointmentRepository;
import com.ooad.repository.ReminderRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ReminderService {
    private final ReminderRepository reminderRepository;
    private final AppointmentRepository appointmentRepository;

    @Transactional
    public ReminderDTO createReminder(Long appointmentId, ReminderDTO dto) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found!"));

        Reminder reminder = new Reminder();
        reminder.setAppointment(appointment);
        reminder.setType(ReminderType.valueOf(dto.getType()));
        reminder.setReminderDateTime(LocalDateTime.parse(dto.getReminderDateTime()));
        reminder.setIsNotified(false);
        reminder.setCreatedAt(LocalDateTime.now());

        Reminder saved = reminderRepository.save(reminder);
        appointment.setReminder(saved);
        appointmentRepository.save(appointment);

        return mapToDTO(saved);
    }

    @Transactional
    public void deleteReminder(Long reminderId) {
        reminderRepository.deleteById(reminderId);
    }

    public List<ReminderDTO> getPendingReminders() {
        return reminderRepository.findByIsNotifiedFalse()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markAsNotified(Long reminderId) {
        Reminder reminder = reminderRepository.findById(reminderId)
                .orElseThrow(() -> new RuntimeException("Reminder not found!"));
        reminder.setIsNotified(true);
        reminderRepository.save(reminder);
    }

    private ReminderDTO mapToDTO(Reminder reminder) {
        return new ReminderDTO(
                reminder.getReminderId(),
                reminder.getReminderDateTime().toString(),
                reminder.getType().name(),
                reminder.getIsNotified(),
                reminder.getAppointment().getAppointmentId()
        );
    }
}
```

### File: backend/src/main/java/com/ooad/service/CalendarService.java

```java
package com.ooad.service;

import com.ooad.entity.Calendar;
import com.ooad.repository.CalendarRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CalendarService {
    private final CalendarRepository calendarRepository;

    public Calendar getCalendarById(Long calendarId) {
        return calendarRepository.findById(calendarId)
                .orElseThrow(() -> new RuntimeException("Calendar not found!"));
    }
}
```

---

## 5. Controllers - REST Endpoints

### File: backend/src/main/java/com/ooad/controller/ReminderController.java

```java
package com.ooad.controller;

import com.ooad.dto.ReminderDTO;
import com.ooad.service.ReminderService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reminders")
@AllArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class ReminderController {
    private final ReminderService reminderService;

    @PostMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> createReminder(
            @PathVariable Long appointmentId,
            @RequestBody ReminderDTO dto) {
        try {
            return ResponseEntity.ok(reminderService.createReminder(appointmentId, dto));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @DeleteMapping("/{reminderId}")
    public ResponseEntity<?> deleteReminder(@PathVariable Long reminderId) {
        try {
            reminderService.deleteReminder(reminderId);
            return ResponseEntity.ok("Reminder deleted successfully!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<?> getPendingReminders() {
        try {
            List<ReminderDTO> reminders = reminderService.getPendingReminders();
            return ResponseEntity.ok(reminders);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/{reminderId}/notify")
    public ResponseEntity<?> markAsNotified(@PathVariable Long reminderId) {
        try {
            reminderService.markAsNotified(reminderId);
            return ResponseEntity.ok("Reminder marked as notified!");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
```

---

## 6. Error Handling

### File: backend/src/main/java/com/ooad/exception/GlobalExceptionHandler.java

```java
package com.ooad.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntimeException(RuntimeException ex, WebRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        body.put("error", "Internal Server Error");
        body.put("message", ex.getMessage());

        return new ResponseEntity<>(body, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGenericException(Exception ex, WebRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("error", "Bad Request");
        body.put("message", ex.getMessage());

        return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
    }
}
```

---

## 7. Test Classes

### File: backend/src/test/java/com/ooad/service/AuthServiceTest.java

```java
package com.ooad.service;

import com.ooad.dto.LoginRequest;
import com.ooad.dto.LoginResponse;
import com.ooad.dto.SignupRequest;
import com.ooad.entity.User;
import com.ooad.repository.NotificationPreferenceRepository;
import com.ooad.repository.UserRepository;
import com.ooad.util.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationPreferenceRepository notificationPrefRepository;

    @Mock
    private JwtTokenProvider tokenProvider;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    public void testSignupSuccess() {
        SignupRequest request = new SignupRequest("testuser", "password", "Test User", "test@example.com", "123456");

        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(new User());
        when(tokenProvider.generateToken(any(), any())).thenReturn("test-token");

        LoginResponse response = authService.signup(request);

        assertNotNull(response);
        assertEquals("test-token", response.getToken());
    }

    @Test
    public void testLoginSuccess() {
        LoginRequest request = new LoginRequest("testuser", "password");
        User user = new User();
        user.setUserId(1L);
        user.setUsername("testuser");
        user.setPassword("hashed-password");
        user.setName("Test User");
        user.setEmail("test@example.com");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "hashed-password")).thenReturn(true);
        when(tokenProvider.generateToken(1L, "testuser")).thenReturn("test-token");

        LoginResponse response = authService.login(request);

        assertNotNull(response);
        assertEquals("test-token", response.getToken());
    }
}
```

---

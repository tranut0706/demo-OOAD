package com.ooad.appointmentmanagement.service;

import com.ooad.appointmentmanagement.entity.User;
import com.ooad.appointmentmanagement.entity.Calendar;
import com.ooad.appointmentmanagement.repository.UserRepository;
import com.ooad.appointmentmanagement.repository.CalendarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CalendarRepository calendarRepository;

    public User getUserById(String userId) {
        return userRepository.findByUserId(userId);
    }

    public User registerUser(String username, String password, String name) {
        if (userRepository.findByUsername(username) != null) {
            throw new RuntimeException("Tên đăng nhập đã tồn tại");
        }
        
        User user = new User();
        user.setUserId("USER_" + java.util.UUID.randomUUID().toString().substring(0, 8));
        user.setUsername(username);
        user.setPassword(password); // In production, use password encoder
        user.setName(name);
        
        // Save user first (so it exists in DB)
        user = userRepository.save(user);
        
        // Create calendar for user and save it
        Calendar calendar = new Calendar();
        calendar.setUser(user);
        calendarRepository.save(calendar);
        
        user.setCalendar(calendar);
        
        return user;
    }

    public User login(String username, String password) {
        User user = userRepository.findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public User createUser(String userId, String name) {
        User user = new User();
        user.setUserId(userId);
        user.setName(name);
        user.setUsername(userId); // Use userId as default username
        user.setPassword("password"); // Default password
        
        Calendar calendar = new Calendar();
        calendar.setUser(user);
        user.setCalendar(calendar);
        
        user = userRepository.save(user);
        calendarRepository.save(calendar);
        return user;
    }



    public User updateUser(String userId, String name) {
        User user = userRepository.findByUserId(userId);
        if (user != null) {
            user.setName(name);
            user = userRepository.save(user);
        }
        return user;
    }

    public void deleteUser(String userId) {
        userRepository.deleteById(userId);
    }
}

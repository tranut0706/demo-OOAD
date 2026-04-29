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

    public User createUser(String userId, String name) {
        User user = new User();
        user.setUserId(userId);
        user.setName(name);
        
        // Create calendar for user
        Calendar calendar = new Calendar();
        calendar.setUser(user);
        user.setCalendar(calendar);
        
        user = userRepository.save(user);
        calendar = calendarRepository.save(calendar);
        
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

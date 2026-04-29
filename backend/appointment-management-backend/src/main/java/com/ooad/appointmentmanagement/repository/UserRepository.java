package com.ooad.appointmentmanagement.repository;

import com.ooad.appointmentmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    User findByUserId(String userId);
    User findByUsername(String username);
}

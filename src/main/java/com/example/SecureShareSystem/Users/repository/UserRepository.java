package com.example.SecureShareSystem.Users.repository;

import com.example.SecureShareSystem.Users.entity.UserRole;
import com.example.SecureShareSystem.Users.entity.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<Users, UUID> {
    Optional<Users> findByEmailAndRole(String email, UserRole role);
}

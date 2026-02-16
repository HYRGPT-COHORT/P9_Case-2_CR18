package com.deloitte.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.deloitte.userservice.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    // 1 - dont need to add function for saving user data

    // 2 - get list of all users

    // 3 - login user - auth them (uses findByEmail + passwordEncoder.matches)

    // 4 - get user by id

    // 5 - get user id by email
    @Query("SELECT u.id FROM User u WHERE u.email = :email")
    Long findIdByEmail(String email);

    // 6 - get user role by id
    @Query("SELECT u.roleId FROM User u WHERE u.id = :userId")
    Integer findRoleById(Long userId);

    // 7 - check if user with email already exists
    User findByEmail(String email);
}

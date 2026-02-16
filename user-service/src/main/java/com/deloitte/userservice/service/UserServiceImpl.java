package com.deloitte.userservice.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.deloitte.userservice.exception.UserAlreadyExistsException;
import com.deloitte.userservice.exception.UserNotFoundException;
import com.deloitte.userservice.model.User;
import com.deloitte.userservice.repository.UserRepository;

@Service
public class UserServiceImpl implements IUserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    public void createUser(String email, String password, String name, String userDescription, Integer roleId){
        log.debug("Creating user with email: {}", email);

        User isUserExist = userRepository.findByEmail(email);
        
        if(isUserExist != null){
            log.warn("User already exists with email: {}", email);
            throw new UserAlreadyExistsException("User with email " + email + " already exists.");
        }

        // Encrypt password before saving
        String encryptedPassword = passwordEncoder.encode(password);
        userRepository.save(new User(roleId, email, encryptedPassword, name, userDescription));

        log.info("User created successfully with email: {}", email);
    }

    public List<User> getAllUsers(){
        log.debug("Fetching all users from database");
        List<User> users = userRepository.findAll();
        log.debug("Found {} users", users.size());
        return users;
    }

    public Boolean loginUser(String email, String password){
        log.debug("Authenticating user with email: {}", email);
        User user = userRepository.findByEmail(email);
        
        if (user == null) {
            log.warn("Authentication failed - user not found: {}", email);
            return false;
        }
        
        // Compare encrypted passwords
        if (passwordEncoder.matches(password, user.getPassword())) {
            log.info("Authentication successful for email: {}", email);
            return true;
        } 
        else {
            log.warn("Authentication failed - wrong password for: {}", email);
            return false;
        }
    }

    public Optional<User> getUserById(Long userId){
        log.debug("Fetching user by ID: {}", userId);
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            log.debug("Found user with ID: {}", userId);
        } else {
            log.debug("No user found with ID: {}", userId);
        }
        return Optional.ofNullable(user);
    }

    public Long getUserIdByEmail(String email) {
        log.debug("Fetching user ID by email: {}", email);
        Long userId = userRepository.findIdByEmail(email);

        if(userId == null) {
            log.warn("User not found with email: {}", email);
            throw new UserNotFoundException("User not found with email: " + email);
        }
        
        log.debug("Found user ID: {} for email: {}", userId, email);
        return userId;
    }

    public Integer getUserRoleById(Long userId) {
        log.debug("Fetching role for user ID: {}", userId);
        Integer roleId = userRepository.findRoleById(userId);

        if(roleId == null) {
            log.warn("User not found with ID: {}", userId);
            throw new UserNotFoundException(userId);
        }

        log.debug("User {} has role: {}", userId, roleId);
        return roleId;
    }

    // List<IssueDto> getIssuesByUserId(Long userId){}

    // List<IssueDto> getIssuesByUsername(String userName){}
}

package com.backend.service;


import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.backend.entity.Role;
import com.backend.entity.User;
import com.backend.exception.NotFoundException;
import com.backend.exception.UnauthorizedException;
import com.backend.repository.AuthRepo;
import com.backend.security.JwtService;

@Service
public class AuthService {
    @Autowired
    private AuthenticationManager authmanager;

    @Autowired
    private JwtService jwtService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
 
    private BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);


    // Inside UserService.java
    @Autowired
    private AuthRepo usersRepository;

    // Master Login Method
    public String verify(User user) {
        Authentication authentication = authmanager.authenticate(
                new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));

        if (authentication.isAuthenticated()) {
            // ALWAYS fetch the real user from DB to get the true role
            User realUser = usersRepository.findByEmail(user.getEmail())
            		.orElseThrow(() -> new NotFoundException("user not found"));
            

            // Pass both username and role to the JWT Service
            return jwtService.generateToken(realUser.getEmail(), realUser.getRole());
        }
        return "Fail";
    }

    // Master Register Method
    public User register(User user) {
        user.setPassword(encoder.encode(user.getPassword()));

        // SECURE: Force all new external registrations to be standard Employees!
        // This completely prevents attackers from sending {"role": "ADMIN"}
        user.setRole(Role.EMPLOYEE);
        
        return usersRepository.save(user);
    }
    
    //get user by id
    public User getById(Long id) {
        return usersRepository.findById(id)
        		.orElseThrow(() -> new NotFoundException("user not found"));
    }
    
    //get all users
    public List<User> getAllUsers(){
    	List<User> allUsers=usersRepository.findAll();
    	return allUsers;
    	
    }
    
    //update user
    public User updateUser(Long id,User request) {
    	User user=getById(id);
    	user.setName(request.getName());
    	user.setEmail(request.getEmail());
    	user.setPassword(passwordEncoder.encode(request.getPassword()));
    	user.setRole(Role.EMPLOYEE);
    	
    	return usersRepository.save(user);


    }
    
    //delete user
     public String deleteUser(Long id) {
    	User user=usersRepository.findById(id)
    			.orElseThrow(() -> new NotFoundException("user not found"));
    	usersRepository.delete(user);
    	return "user deleted successfully";
    	
    	
    }
}
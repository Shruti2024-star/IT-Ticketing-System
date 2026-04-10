package com.backend.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.backend.entity.User;
import com.backend.service.AuthService;

@RestController
@CrossOrigin

public class AuthController {

    @Autowired
    AuthService userService;

    @PostMapping("/register")
    public User register(@RequestBody User user){

        return userService.register(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody User user){
        return userService.verify(user);
    }
    
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
    	return userService.getById(id);
    	
    }
    
    @GetMapping("/allUsers")
    public List<User> allUsers(){
    	return userService.getAllUsers();
    }
    
    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id,@RequestBody User user) {
    	return userService.updateUser(id,user);
    }
    
    
    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
    	return userService.deleteUser(id);
    	
    }

}

package com.backend.repository;


import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.backend.entity.Role;
import com.backend.entity.User;


@Repository
public interface AuthRepo extends JpaRepository<User,Long> {

    Optional<User> findByEmail(String username);
    
    Optional<User> findById(Long id);
    
	List<User> findByRole(Role role);
    


}
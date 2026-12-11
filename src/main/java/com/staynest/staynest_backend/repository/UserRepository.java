package com.staynest.staynest_backend.repository;

import com.staynest.staynest_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    // create , update , fetch , delete users
    // used in authentication
    Optional<User> findByEmail(String email);
}

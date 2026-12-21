package com.fundoonotes.repository;

import com.fundoonotes.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Data builds the query from the method name
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}

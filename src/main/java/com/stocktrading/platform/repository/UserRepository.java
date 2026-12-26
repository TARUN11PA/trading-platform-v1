
package com.stocktrading.platform.repository;

import com.stocktrading.platform.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // at the time of login user exists or not
    Optional<User> findByEmail(String email);

    //at the time of registration user already exist or not
    boolean existsByEmail(String email);
}

package com.ir12.borrowHub.repository;

import com.ir12.borrowHub.domain.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    AppUser findByUsername(String username);
    boolean existsByEmail(String email);
}

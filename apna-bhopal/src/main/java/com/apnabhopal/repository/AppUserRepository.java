package com.apnabhopal.repository;

import com.apnabhopal.entity.AppUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByMobile(String mobile);

    Optional<AppUser> findByEmailIgnoreCase(String email);
}

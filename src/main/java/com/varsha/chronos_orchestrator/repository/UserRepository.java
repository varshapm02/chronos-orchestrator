package com.varsha.chronos_orchestrator.repository;

import com.varsha.chronos_orchestrator.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
}
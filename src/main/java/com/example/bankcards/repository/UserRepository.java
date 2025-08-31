package com.example.bankcards.repository;

import com.example.bankcards.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends CrudRepository<User, UUID> {
    List<User> findAll(Pageable pageable);
    Optional<User> findByLogin(String login);
}

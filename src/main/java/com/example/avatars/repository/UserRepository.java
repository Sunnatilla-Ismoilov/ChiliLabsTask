package com.example.avatars.repository;

import com.example.avatars.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    @Query("select u from User u where lower(u.email) = lower(:identifier) or u.phone = :identifier or lower(u.nickname) = lower(:identifier)")
    Optional<User> findByAnyIdentifier(@Param("identifier") String identifier);

    @Query("select count(u) from User u where lower(u.email) = lower(:identifier) or u.phone = :identifier or lower(u.nickname) = lower(:identifier)")
    long countByAnyIdentifier(@Param("identifier") String identifier);
}

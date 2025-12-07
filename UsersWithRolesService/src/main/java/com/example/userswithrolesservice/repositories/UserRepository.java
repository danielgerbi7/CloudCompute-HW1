package com.example.userswithrolesservice.repositories;

import com.example.userswithrolesservice.entities.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, String> {

    boolean existsByEmail(String email);

    Optional<UserEntity> findByEmailAndPassword(String email, String password);

    Page<UserEntity> findByEmailEndingWith(String domain, Pageable pageable);

    @Query("SELECT u FROM UserEntity u JOIN u.roles r WHERE r.name = :roleName")
    Page<UserEntity> findByRolesContaining(@Param("roleName") String roleName, Pageable pageable);

    Page<UserEntity> findByRegistrationTimestampAfter(OffsetDateTime from, Pageable pageable);
}

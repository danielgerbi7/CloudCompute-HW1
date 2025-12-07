package com.example.userswithrolesservice.repositories;

import com.example.userswithrolesservice.entities.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<RoleEntity, String> {
}


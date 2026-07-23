package com.example.identityservice.models.repositories;

import com.example.identityservice.models.constants.RoleName;
import com.example.identityservice.models.entities.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Transactional
public interface IRoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByRoleName(RoleName roleName);
}

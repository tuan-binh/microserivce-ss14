package com.example.identityservice.models.services.impl;

import com.example.identityservice.exceptions.HttpNotFoundException;
import com.example.identityservice.models.constants.RoleName;
import com.example.identityservice.models.entities.Role;
import com.example.identityservice.models.repositories.IRoleRepository;
import com.example.identityservice.models.services.IRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements IRoleService {
    private final IRoleRepository roleRepository;

    @Override
    public Role findByRoleName(RoleName roleName) {
        return roleRepository.findByRoleName(roleName).orElseThrow(() -> new HttpNotFoundException("role: " + roleName + " not found"));
    }
}
package com.example.identityservice.models.services;

import com.example.identityservice.models.constants.RoleName;
import com.example.identityservice.models.entities.Role;

public interface IRoleService {
    Role findByRoleName(RoleName roleName);
}

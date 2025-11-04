package io.namiraaulia.sidating_app_be.restservice;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.namiraaulia.sidating_app_be.model.Role;
import io.namiraaulia.sidating_app_be.repository.RoleRepository;

@Service
public class RoleRestServiceImpl implements RoleRestService {
    @Autowired
    private RoleRepository roleRepository;
    
    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public Role getRoleByRoleName (String name) {
        return roleRepository.findByRoleName(name).orElse (null);
    }
}
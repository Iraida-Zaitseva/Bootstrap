package ru.kata.spring.boot_security.demo.service;

import ru.kata.spring.boot_security.demo.model.RoleEntity;

import java.util.List;

public interface RoleService {

    List<RoleEntity> getAllRoles();

    RoleEntity getRoleById(Long id);

    void createRole(RoleEntity role);

    void updateRole(RoleEntity role);

    void deleteRole(Long id);
}

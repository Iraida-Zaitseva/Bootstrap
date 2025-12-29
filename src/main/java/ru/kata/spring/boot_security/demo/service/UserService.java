package ru.kata.spring.boot_security.demo.service;

import org.springframework.security.core.userdetails.UserDetailsService;
import ru.kata.spring.boot_security.demo.model.UserEntity;

import java.util.List;
import java.util.Set;

public interface UserService extends UserDetailsService {

    List<UserEntity> getAllUsers();

    void createUser(UserEntity user, Set<Long> roleIds);

    void updateUser(UserEntity user, Set<Long> roleIds);

    void deleteById(Long id);
}

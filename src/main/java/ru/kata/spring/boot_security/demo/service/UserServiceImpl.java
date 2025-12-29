package ru.kata.spring.boot_security.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kata.spring.boot_security.demo.model.RoleEntity;
import ru.kata.spring.boot_security.demo.model.UserEntity;
import ru.kata.spring.boot_security.demo.repository.UserRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service("userServiceImpl")
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           RoleService roleService,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with username: " + username));
    }

    @Override
    public List<UserEntity> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public void createUser(UserEntity user, Set<Long> roleIds) {
        normalizeUsernameFromEmailIfNeeded(user);

        if (isBlank(user.getUsername()) || isBlank(user.getPassword())) {
            throw new IllegalArgumentException("Username and password cannot be empty");
        }

        String username = user.getUsername().trim();
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("User with username '" + username + "' already exists.");
        }

        user.setUsername(username);
        user.setRoles(resolveRolesOrDefault(roleIds));
        user.setPassword(passwordEncoder.encode(user.getPassword().trim()));

        userRepository.save(user);
    }

    @Override
    public void updateUser(UserEntity updatedUser, Set<Long> roleIds) {
        UserEntity existingUser = getUserById(updatedUser.getId());

        normalizeUsernameFromEmailIfNeeded(updatedUser);

        String incomingUsername = updatedUser.getUsername();
        if (isBlank(incomingUsername)) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        incomingUsername = incomingUsername.trim();

        if (!incomingUsername.equals(existingUser.getUsername())) {
            Optional<UserEntity> other = userRepository.findByUsername(incomingUsername);
            if (other.isPresent() && !other.get().getId().equals(existingUser.getId())) {
                throw new IllegalArgumentException("User with username '" + incomingUsername + "' already exists.");
            }
        }

        existingUser.setFirstName(updatedUser.getFirstName());
        existingUser.setLastName(updatedUser.getLastName());
        existingUser.setAge(updatedUser.getAge());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setUsername(incomingUsername);

        if (roleIds != null && !roleIds.isEmpty()) {
            existingUser.setRoles(resolveRolesOrDefault(roleIds));
        }

        if (!isBlank(updatedUser.getPassword())) {
            existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword().trim()));
        }

        userRepository.save(existingUser);
    }

    @Override
    public void deleteById(Long id) {

        UserEntity user = getUserById(id);
        userRepository.delete(user);
    }


    private UserEntity getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    private Set<RoleEntity> resolveRolesOrDefault(Set<Long> roleIds) {
        Set<RoleEntity> roles = new HashSet<>();

        if (roleIds != null && !roleIds.isEmpty()) {
            for (Long roleId : roleIds) {
                roles.add(roleService.getRoleById(roleId));
            }
        }

        if (roles.isEmpty()) {
            RoleEntity userRole = roleService.getAllRoles().stream()
                    .filter(r -> "ROLE_USER".equals(r.getName()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Default role ROLE_USER not found"));
            roles.add(userRole);
        }

        return roles;
    }

    private void normalizeUsernameFromEmailIfNeeded(UserEntity user) {
        if (!isBlank(user.getEmail()) && isBlank(user.getUsername())) {
            user.setUsername(user.getEmail().trim());
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}

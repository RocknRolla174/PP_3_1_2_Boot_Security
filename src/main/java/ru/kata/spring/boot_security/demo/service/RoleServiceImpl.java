package ru.kata.spring.boot_security.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.kata.spring.boot_security.demo.model.Role;
import ru.kata.spring.boot_security.demo.model.User;
import ru.kata.spring.boot_security.demo.repository.RoleRepository;
import ru.kata.spring.boot_security.demo.repository.UserRepository;

import javax.annotation.PostConstruct;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RoleServiceImpl implements RoleService {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public RoleServiceImpl(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void init() {
        System.out.println("=== INITIALIZING DEFAULT DATA ===");
        createDefaultRolesAndUsers();
    }

    private void createDefaultRolesAndUsers() {
        // Create roles
        Role roleAdmin = new Role("ROLE_ADMIN");
        Role roleUser = new Role("ROLE_USER");

        if (roleRepository.findByName("ROLE_ADMIN") == null) {
            roleRepository.save(roleAdmin);
            System.out.println("=== CREATED ROLE: ROLE_ADMIN ===");
        } else {
            roleAdmin = roleRepository.findByName("ROLE_ADMIN");
            System.out.println("=== ROLE ALREADY EXISTS: ROLE_ADMIN ===");
        }

        if (roleRepository.findByName("ROLE_USER") == null) {
            roleRepository.save(roleUser);
            System.out.println("=== CREATED ROLE: ROLE_USER ===");
        } else {
            roleUser = roleRepository.findByName("ROLE_USER");
            System.out.println("=== ROLE ALREADY EXISTS: ROLE_USER ===");
        }

        // Create admin user
        if (userRepository.findByUsername("admin") == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin")); // Кодируем пароль!
            admin.setEmail("admin@example.com");
            admin.setFirstName("Admin");
            admin.setLastName("User");

            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(roleAdmin);
            adminRoles.add(roleUser);
            admin.setRoles(adminRoles);

            userRepository.save(admin);
            System.out.println("=== CREATED ADMIN USER: admin/admin ===");
        } else {
            System.out.println("=== ADMIN USER ALREADY EXISTS ===");
        }

        // Create regular user
        if (userRepository.findByUsername("user") == null) {
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("user")); // Кодируем пароль!
            user.setEmail("user@example.com");
            user.setFirstName("Regular");
            user.setLastName("User");

            Set<Role> userRoles = new HashSet<>();
            userRoles.add(roleUser);
            user.setRoles(userRoles);

            userRepository.save(user);
            System.out.println("=== CREATED REGULAR USER: user/user ===");
        } else {
            System.out.println("=== REGULAR USER ALREADY EXISTS ===");
        }
    }

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    public Role getRoleById(Long id) {
        return roleRepository.findById(id).orElse(null);
    }

    @Override
    public void saveRole(Role role) {
        roleRepository.save(role);
    }

    @Override
    public Role findByName(String name) {
        return roleRepository.findByName(name);
    }
}
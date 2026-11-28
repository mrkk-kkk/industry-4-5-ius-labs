package ua.kneu.creditconclusion.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kneu.creditconclusion.dto.UserView;
import ua.kneu.creditconclusion.entity.Role;
import ua.kneu.creditconclusion.entity.User;
import ua.kneu.creditconclusion.exception.NotFoundException;
import ua.kneu.creditconclusion.repository.RoleRepository;
import ua.kneu.creditconclusion.repository.UserRepository;
import ua.kneu.creditconclusion.security.Roles;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Завантаження користувача для Spring Security, реєстрація та керування ролями. */
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    /** Викликається Spring Security під час входу: ролі з БД перетворюються на GrantedAuthority. */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(normalize(username))
                .orElseThrow(() -> new UsernameNotFoundException("Користувача не знайдено: " + username));

        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority(role.getName()))
                .toList();

        // стандартний клас User зі Spring Security: equals/hashCode за логіном потрібні SessionRegistry
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities)
                .disabled(!user.isEnabled())
                .build();
    }

    /** Реєстрація: пароль хешується BCrypt, новий користувач отримує роль ROLE_USER. */
    @Transactional
    public User register(String username, String rawPassword) {
        String login = normalize(username);
        if (userRepository.existsByUsername(login)) {
            throw new IllegalArgumentException("Користувач з таким логіном уже існує");
        }
        User user = new User();
        user.setUsername(login);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.getRoles().add(role(Roles.USER));
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<UserView> findAll() {
        return userRepository.findAllByOrderByUsernameAsc().stream()
                .map(u -> new UserView(u.getId(), u.getUsername(), u.isEnabled(), u.getCreatedAt(),
                        u.getRoles().stream().map(Role::getName).collect(Collectors.toCollection(TreeSet::new))))
                .toList();
    }

    /** Адміністратор змінює ролі. Повертає логін, щоб завершити сесії цього користувача. */
    @Transactional
    public String updateRoles(Long userId, Set<String> roleNames, String currentAdmin) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("Користувача", userId));
        if (roleNames.isEmpty()) {
            throw new IllegalArgumentException("Користувач повинен мати хоча б одну роль");
        }
        if (user.getUsername().equals(currentAdmin) && !roleNames.contains(Roles.ADMIN)) {
            throw new IllegalArgumentException("Не можна зняти роль адміністратора із себе");
        }
        Set<Role> roles = new HashSet<>();
        for (String name : roleNames) {
            roles.add(role(name));
        }
        user.setRoles(roles);
        return user.getUsername();
    }

    /** Створює ролі та першого адміністратора, якщо їх ще немає. */
    @Transactional
    public void ensureRolesAndAdmin(String adminUsername, String adminPassword) {
        for (String name : Roles.ALL) {
            if (roleRepository.findByName(name).isEmpty()) {
                roleRepository.save(new Role(name));
            }
        }
        if (adminPassword == null || adminPassword.isBlank()) {
            return;
        }
        String login = normalize(adminUsername);
        if (!userRepository.existsByUsername(login)) {
            User admin = new User();
            admin.setUsername(login);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.getRoles().add(role(Roles.ADMIN));
            userRepository.save(admin);
        }
    }

    private Role role(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new IllegalArgumentException("Невідома роль: " + name));
    }

    private static String normalize(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}

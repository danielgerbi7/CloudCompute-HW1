package com.example.userswithrolesservice.services;

import com.example.userswithrolesservice.boundaries.NewUserBoundary;
import com.example.userswithrolesservice.boundaries.UpdateUserBoundary;
import com.example.userswithrolesservice.boundaries.UserBoundary;
import com.example.userswithrolesservice.entities.RoleEntity;
import com.example.userswithrolesservice.entities.UserEntity;
import com.example.userswithrolesservice.repositories.RoleRepository;
import com.example.userswithrolesservice.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional
    @Override
    public UserBoundary createUser(NewUserBoundary newUser) {
        if (newUser.getEmail() == null || !isValidEmail(newUser.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email");
        }
        if (newUser.getName() == null || newUser.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        }
        if (!isValidPassword(newUser.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid password");
        }
        if (newUser.getRoles() == null || newUser.getRoles().isEmpty()
                || newUser.getRoles().stream().anyMatch(r -> r == null || r.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Roles are required");
        }

        if (userRepository.existsByEmail(newUser.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already exists");
        }

        OffsetDateTime now = OffsetDateTime.now();

        UserEntity entity = new UserEntity();
        entity.setEmail(newUser.getEmail());
        entity.setName(newUser.getName());
        entity.setPassword(newUser.getPassword());
        entity.setRegistrationTimestamp(now);
        entity.setRoles(convertToRoleEntities(newUser.getRoles()));

        entity = userRepository.save(entity);

        return toBoundary(entity);
    }

    @Transactional
    @Override
    public void updateUser(String email, String password, UpdateUserBoundary update) {
        UserEntity existing = userRepository.findById(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        
        if (!existing.getPassword().equals(password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong password");
        }

        if (update.getName() != null && !update.getName().isBlank()) {
            existing.setName(update.getName());
        }

        if (update.getPassword() != null) {
            if (!isValidPassword(update.getPassword())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid new password");
            }
            existing.setPassword(update.getPassword());
        }

        if (update.getRoles() != null) {
            if (update.getRoles().isEmpty()
                    || update.getRoles().stream().anyMatch(r -> r == null || r.isBlank())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid roles");
            }
            existing.setRoles(convertToRoleEntities(update.getRoles()));
        }

        userRepository.save(existing);
    }

    @Transactional(readOnly = true)
    @Override
    public UserBoundary getUserByEmailAndPassword(String email, String password) {
        UserEntity entity = userRepository.findByEmailAndPassword(email, password)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        return toBoundary(entity);
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserBoundary> getAllUsers(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        Page<UserEntity> pageResult = userRepository.findAll(pageable);
        return pageResult.getContent()
                .stream()
                .map(this::toBoundary)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserBoundary> getUsersByEmailDomain(String domain, int page, int size) {
        if (domain == null || domain.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Domain is required");
        }
        Pageable pageable = buildPageable(page, size);

        String suffix = "@" + domain;

        Page<UserEntity> pageResult =
                userRepository.findByEmailEndingWith(suffix, pageable);

        return pageResult.getContent()
                .stream()
                .map(this::toBoundary)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserBoundary> getUsersByRole(String role, int page, int size) {
        if (role == null || role.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role is required");
        }
        Pageable pageable = buildPageable(page, size);

        Page<UserEntity> pageResult =
                userRepository.findByRolesContaining(role, pageable);

        return pageResult.getContent()
                .stream()
                .map(this::toBoundary)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public List<UserBoundary> getUsersByRegistrationToday(int page, int size) {
        Pageable pageable = buildPageable(page, size);

        OffsetDateTime since = OffsetDateTime.now().minusHours(24);

        Page<UserEntity> pageResult =
                userRepository.findByRegistrationTimestampAfter(since, pageable);

        return pageResult.getContent()
                .stream()
                .map(this::toBoundary)
                .toList();
    }
    @Transactional
    @Override
    public void deleteAllUsers() {
        userRepository.deleteAll();
    }


    private UserBoundary toBoundary(UserEntity e) {
        return new UserBoundary(
                e.getEmail(),
                e.getName(),
                e.getRegistrationTimestamp(),
                convertToRoleNames(e.getRoles())
        );
    }

    private Pageable buildPageable(int page, int size) {
        if (page < 0 || size <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid page/size");
        }
        Sort sort = Sort.by(Sort.Order.desc("registrationTimestamp"),
                Sort.Order.asc("email"));
        return PageRequest.of(page, size, sort);
    }

    private boolean isValidEmail(String email) {
        Pattern pattern = Pattern.compile("^[^@]+@[^@]+\\.[^@]+$");
        return pattern.matcher(email).matches();
    }

    private boolean isValidPassword(String password) {
        if (password == null || password.length() < 3) {
            return false;
        }
        boolean hasDigit = false;
        boolean hasLower = false;
        boolean hasUpper = false;

        for (char c : password.toCharArray()) {
            if (Character.isDigit(c)) hasDigit = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isUpperCase(c)) hasUpper = true;
        }
        return hasDigit && hasLower && hasUpper;
    }

    private Set<RoleEntity> convertToRoleEntities(List<String> roleNames) {
        Set<RoleEntity> roles = new HashSet<>();
        for (String roleName : roleNames) {
            RoleEntity role = roleRepository.findById(roleName)
                    .orElseGet(() -> {
                        RoleEntity newRole = new RoleEntity(roleName);
                        return roleRepository.save(newRole);
                    });
            roles.add(role);
        }
        return roles;
    }

    private List<String> convertToRoleNames(Set<RoleEntity> roles) {
        return roles.stream()
                .map(RoleEntity::getName)
                .collect(Collectors.toList());
    }
}

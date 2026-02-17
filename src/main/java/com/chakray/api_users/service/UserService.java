package com.chakray.api_users.service;

import com.chakray.api_users.dto.*;
import com.chakray.api_users.model.Address;
import com.chakray.api_users.model.User;
import com.chakray.api_users.repository.UserRepository;
import com.chakray.api_users.security.CryptoService;
import org.springframework.stereotype.Service;
import com.chakray.api_users.validation.ValidationUtils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CryptoService cryptoService;
    private static final ZoneId MG = ZoneId.of("Indian/Antananarivo");
    private static final DateTimeFormatter MG_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final Set<String> ALLOWED_FIELDS =
            Set.of("email", "id", "name", "phone", "tax_id", "created_at");

    private static final Set<String> ALLOWED_OPERATORS =
            Set.of("co", "eq", "sw", "ew");

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public UserService(UserRepository userRepository, CryptoService cryptoService) {
        this.userRepository = userRepository;
        this.cryptoService = cryptoService;
    }

    public List<User> getUsers(String sortedBy, String filter) {

        log.info("Fetching users: sortedBy={} filter={}", sortedBy, filter);

        List<User> users = userRepository.findAll();

        if (filter != null) {
            if (filter.isBlank()) {
                log.warn("Invalid filter: empty");
                throw new IllegalArgumentException("filter should not be empty");
            }
            users = applyFilter(users, filter);
        }

        if (sortedBy != null && !sortedBy.isBlank()) {
            users = applySort(users, sortedBy);
        }

        log.debug("Users fetched: count={}", users.size());
        return users;
    }



    public UserResponse toResponse(User u) {

        String createdAt = u.getCreatedAt().format(MG_FMT);
        var addressResponses = (u.getAddresses() == null)
                ? List.<AddressResponse>of()
                : u.getAddresses().stream()
                .map(a -> new AddressResponse(
                        a.getId(),
                        a.getName(),
                        a.getStreet(),
                        a.getCountryCode()
                ))
                .toList();

        return new UserResponse(
                u.getId(),
                u.getEmail(),
                u.getName(),
                u.getPhone(),
                u.getTaxId(),
                createdAt,
                addressResponses
        );
    }


    public User createUser(UserCreateRequest req) {

        log.info("Creating user with tax_id={}", req.taxId());

        if (userRepository.existsByTaxId(req.taxId())) {
            throw new IllegalArgumentException("tax_id already exists");
        }

        if (!ValidationUtils.isValidRfc(req.taxId())) {
            throw new IllegalArgumentException("Invalid RFC tax_id");
        }

        if (!ValidationUtils.isValidPhone(req.phone())) {
            throw new IllegalArgumentException("Invalid phone (AndresFormat/10digits)");
        }

        String encryptedPassword = cryptoService.encrypt(req.password());

        LocalDateTime createdAt = LocalDateTime.now(MG); // Madagascar time

        var addresses = (req.addresses() == null)
                ? List.<Address>of()
                : req.addresses().stream().map(a -> {
            var addr = new Address();
            addr.setId(a.id());
            addr.setName(a.name());
            addr.setStreet(a.street());
            addr.setCountryCode(a.countryCode());
            return addr;
        }).toList();

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setName(req.name());
        user.setEmail(req.email());
        user.setPhone(req.phone());
        user.setTaxId(req.taxId());
        user.setPassword(encryptedPassword);
        user.setCreatedAt(createdAt);
        user.setAddresses(addresses);

        userRepository.save(user);
        log.info("User created: id={} tax_id={}", user.getId(), user.getTaxId());
        return user;

    }


    public User patchUser(UUID id, UserPatchRequest req) {
        log.info("Patching user: id={} field={}", id, req.field());
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        String field = req.field();
        String value = req.value();

        switch (field) {
            case "name" -> user.setName(value);
            case "email" -> user.setEmail(value);
            case "phone" -> {
                if (!ValidationUtils.isValidPhone(value)) {
                    throw new IllegalArgumentException("Invalid phone (AndresFormat/10digits)");
                }
                user.setPhone(value);
            }

            case "tax_id" -> {
                if (!ValidationUtils.isValidRfc(value)) {
                    throw new IllegalArgumentException("Invalid RFC tax_id");
                }
                if (userRepository.existsByTaxId(value)) {
                    throw new IllegalArgumentException("tax_id already exists");
                }
                user.setTaxId(value);
            }
            case "password" -> {
                log.info("Updating password for user id={}", id);
                user.setPassword(cryptoService.encrypt(value));
            }            default -> throw new IllegalArgumentException("Invalid patch field");
        }

        userRepository.save(user);
        log.info("User patched: id={} field={}", id, field);
        return user;

    }

    public void deleteUser(UUID id) {
        if (userRepository.findById(id).isEmpty()) {
            log.warn("User not found: id={}", id);
            throw new IllegalArgumentException("User not found");
        }

        log.info("Deleting user with id={}", id);
        userRepository.delete(id);
        log.info("User deleted: id={}", id);
    }

    public boolean login(LoginRequest req) {

        log.info("Login attempt for tax_id={}", req.taxId());
        User user = userRepository.findByTaxId(req.taxId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        String plain = cryptoService.decrypt(user.getPassword());
        if (!plain.equals(req.password())) {
            log.warn("Invalid credentials for tax_id={}", req.taxId());
            throw new IllegalArgumentException("Invalid credentials");
        }

        log.info("Login success for tax_id={}", req.taxId());
        return true;
    }

    private List<User> applySort(List<User> users, String sortedBy) {
        Comparator<User> comparator = switch (sortedBy) {
            case "name" -> Comparator.comparing(User::getName);
            case "email" -> Comparator.comparing(User::getEmail);
            case "phone" -> Comparator.comparing(User::getPhone);
            case "tax_id" -> Comparator.comparing(User::getTaxId);
            case "created_at" -> Comparator.comparing(User::getCreatedAt);
            case "id" -> Comparator.comparing(User::getId);
            default -> throw new IllegalArgumentException("Invalid sort field");
        };
        return users.stream().sorted(comparator).toList();
    }

    private List<User> applyFilter(List<User> users, String filter) {

        String[] parts = filter.split("\\+");

        if (parts.length != 3) {
            throw new IllegalArgumentException(
                    "Filter must follow format: field+operator+value"
            );
        }

        String field = parts[0];
        String operator = parts[1];
        String value = parts[2];

        if (!ALLOWED_FIELDS.contains(field)) {
            throw new IllegalArgumentException("Invalid filter field");
        }

        if (!ALLOWED_OPERATORS.contains(operator)) {
            throw new IllegalArgumentException("Invalid filter operator");
        }

        return users.stream()
                .filter(u -> matches(u, field, operator, value))
                .toList();
    }


    private boolean matches(User user, String field, String operator, String value) {
        String fieldValue = switch (field) {
            case "name" -> user.getName();
            case "email" -> user.getEmail();
            case "phone" -> user.getPhone();
            case "tax_id" -> user.getTaxId();
            case "id" -> user.getId().toString();
            case "created_at" -> user.getCreatedAt().format(MG_FMT);
            default -> throw new IllegalArgumentException("Invalid filter field");
        };
        if (fieldValue == null) fieldValue = "";

        return switch (operator) {
            case "co" -> fieldValue.contains(value);
            case "eq" -> fieldValue.equals(value);
            case "sw" -> fieldValue.startsWith(value);
            case "ew" -> fieldValue.endsWith(value);
            default -> throw new IllegalArgumentException("Invalid filter operator");
        };
    }
}


package com.chakray.api_users.repository;

import com.chakray.api_users.model.Address;
import jakarta.annotation.PostConstruct;
import com.chakray.api_users.model.User;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UserRepository {
    private final Map<UUID, User> users = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {

        ZoneId mg = ZoneId.of("Indian/Antananarivo");
        LocalDateTime fixed = LocalDateTime.of(2026, 1, 1, 0, 0);

        User u1 = new User();
        u1.setId(UUID.randomUUID());
        u1.setEmail("user1@mail.com");
        u1.setName("user1");
        u1.setPhone("+1 55 555 555 55");
        u1.setTaxId("AARR990101XXX");
        u1.setPassword("Qk7d8HkLzP2s9VxYt6RnJw=="); //1234
        u1.setCreatedAt(fixed);

        Address a1 = new Address();
        a1.setId(1);
        a1.setName("workaddress");
        a1.setStreet("street No. 1");
        a1.setCountryCode("UK");

        Address a2 = new Address();
        a2.setId(2);
        a2.setName("homeaddress");
        a2.setStreet("street No. 2");
        a2.setCountryCode("AU");

        u1.setAddresses(List.of(a1, a2));

        // u2, u3 similares con taxId distintos
        User u2 = new User();
        u2.setId(UUID.randomUUID());
        u2.setEmail("user2@mail.com");
        u2.setName("user2");
        u2.setPhone("+1 55 111 111 11");
        u2.setTaxId("BEMM990101XXX");
        u2.setPassword("Xf92Ld8sKq7Pw2HnRt5ZmA=="); //password
        u2.setCreatedAt(fixed);
        u2.setAddresses(List.of(a1));

        User u3 = new User();
        u3.setId(UUID.randomUUID());
        u3.setEmail("user3@mail.com");
        u3.setName("user3");
        u3.setPhone("+1 55 222 222 22");
        u3.setTaxId("CAGG990101XXX");
        u3.setPassword("R8mQw3LpZx6TnVb1Ks9HdA=="); //admin123
        u3.setCreatedAt(fixed);
        u3.setAddresses(List.of(a2));

        users.put(u1.getId(), u1);
        users.put(u2.getId(), u2);
        users.put(u3.getId(), u3);
    }


    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(users.get(id));
    }

    public void save(User user) {
        users.put(user.getId(), user);
    }

    public void delete(UUID id) {
        users.remove(id);
    }

    public boolean existsByTaxId(String taxId) {
        return users.values().stream()
                .anyMatch(u -> u.getTaxId().equalsIgnoreCase(taxId));
    }

    public Optional<User> findByTaxId(String taxId) {
        return users.values().stream()
                .filter(u -> u.getTaxId().equalsIgnoreCase(taxId))
                .findFirst();
    }
}

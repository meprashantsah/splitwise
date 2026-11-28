package com.prashant.splitwise.auth.user;

import com.prashant.splitwise.auth.user.dto.CreateUserRequest;
import com.prashant.splitwise.auth.user.dto.UserResponse;
import com.prashant.splitwise.common.exception.RecordNotFoundException;
import com.prashant.splitwise.common.exception.ResourceConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final String DEFAULT_TIME_ZONE = "UTC";
    private static final String DEFAULT_CURRENCY = "INR";

    private final UserRepository userRepository;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        var email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(email)) {
            throw new ResourceConflictException("A user with this email already exists");
        }

        var user = User.builder()
                .name(request.name().trim())
                .email(email)
                .upiId(request.upiId())
                .timeZone(request.timeZone() != null ? request.timeZone() : DEFAULT_TIME_ZONE)
                .defaultCurrency(request.defaultCurrency() != null ? request.defaultCurrency() : DEFAULT_CURRENCY)
                .build();

        return UserResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(UUID userId) {
        return UserResponse.from(getUserEntity(userId));
    }

    /** Used by other modules (expense, payment) that need to link to a user. */
    @Transactional(readOnly = true)
    public User getUserEntity(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RecordNotFoundException("User not found with id: " + userId));
    }

    /** Loads several users at once; fails if any id doesn't exist. */
    @Transactional(readOnly = true)
    public List<User> getUserEntities(Collection<UUID> userIds) {
        Set<UUID> uniqueIds = new HashSet<>(userIds);
        List<User> users = userRepository.findAllById(uniqueIds);
        if (users.size() != uniqueIds.size()) {
            Set<UUID> found = new HashSet<>();
            users.forEach(user -> found.add(user.getId()));
            uniqueIds.removeAll(found);
            throw new RecordNotFoundException("Users not found with ids: " + uniqueIds);
        }
        return users;
    }
}
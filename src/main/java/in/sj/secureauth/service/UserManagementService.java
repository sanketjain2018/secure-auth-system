
package in.sj.secureauth.service;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import in.sj.secureauth.dto.user.UpdateUserRequest;
import in.sj.secureauth.dto.user.UserResponse;
import in.sj.secureauth.entity.User;
import in.sj.secureauth.repository.UserRepository;

@Service
public class UserManagementService {

    private final UserRepository userRepository;

    public UserManagementService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // GET ALL USERS
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // GET USER BY ID
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {

        User user = findUserById(id);

        return convertToResponse(user);
    }

    // UPDATE USER DETAILS
    @Transactional
    public UserResponse updateUser(
            Long id,
            UpdateUserRequest request) {

        User user = findUserById(id);

        String fullName = request.getFullName().trim();
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmailAndIdNot(email, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        boolean emailChanged = !user.getEmail().equalsIgnoreCase(email);

        user.setFullName(fullName);
        user.setEmail(email);

        // Require email verification when email changes.
        if (emailChanged) {
            user.setEmailVerified(false);
        }

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }

    // ENABLE OR DISABLE USER
    @Transactional
    public UserResponse updateUserStatus(
            Long id,
            boolean enabled) {

        User user = findUserById(id);

        // Prevent admin from disabling their own account.
        if (!enabled && isCurrentUser(user)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot deactivate your own account"
            );
        }

        user.setEnabled(enabled);

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }

    // UPDATE USER ROLE
    @Transactional
    public UserResponse updateUserRole(
            Long id,
            String role) {

        User user = findUserById(id);

        if (role == null ||
                (!role.equals("USER") && !role.equals("ADMIN"))) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid role. Allowed roles are USER and ADMIN"
            );
        }

        // Prevent admin from removing their own ADMIN role.
        if (role.equals("USER") && isCurrentUser(user)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot remove your own ADMIN role"
            );
        }

        user.setRole(role);

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }

    // CHECK CURRENT AUTHENTICATED USER
    private boolean isCurrentUser(User user) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return user.getEmail().equalsIgnoreCase(
                authentication.getName()
        );
    }

    // FIND USER
    private User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found with ID: " + id
                ));
    }

    // CONVERT ENTITY INTO DTO
    private UserResponse convertToResponse(User user) {

        UserResponse response = new UserResponse();

        response.setId(user.getId());
        response.setFullName(user.getFullName());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setEnabled(user.isEnabled());
        response.setCreatedAt(user.getCreatedAt());

        return response;
    }
}

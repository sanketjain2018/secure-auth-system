package in.sj.secureauth.service;

import java.util.List;

import org.springframework.http.HttpStatus;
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

        if (userRepository.existsByEmailAndIdNot(
                request.getEmail(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
    }

    // ENABLE OR DISABLE USER
    @Transactional
    public UserResponse updateUserStatus(
            Long id,
            boolean enabled) {

        User user = findUserById(id);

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

        user.setRole(role);

        User updatedUser = userRepository.save(user);

        return convertToResponse(updatedUser);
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
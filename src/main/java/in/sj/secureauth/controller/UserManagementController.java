package in.sj.secureauth.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import in.sj.secureauth.dto.user.UpdateUserRequest;
import in.sj.secureauth.dto.user.UpdateUserRoleRequest;
import in.sj.secureauth.dto.user.UpdateUserStatusRequest;
import in.sj.secureauth.dto.user.UserResponse;
import in.sj.secureauth.service.UserManagementService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin/users")
public class UserManagementController {

    private final UserManagementService userManagementService;

    public UserManagementController(
            UserManagementService userManagementService) {

        this.userManagementService = userManagementService;
    }

    // GET ALL USERS
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        return ResponseEntity.ok(
                userManagementService.getAllUsers()
        );
    }

    // GET USER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                userManagementService.getUserById(id)
        );
    }

    // UPDATE USER DETAILS
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {

        return ResponseEntity.ok(
                userManagementService.updateUser(id, request)
        );
    }

    // ENABLE OR DISABLE USER
    @PatchMapping("/{id}/status")
    public ResponseEntity<UserResponse> updateUserStatus(
            @PathVariable Long id,
            @RequestBody UpdateUserStatusRequest request) {

        return ResponseEntity.ok(
                userManagementService.updateUserStatus(
                        id,
                        request.isEnabled()
                )
        );
    }

    // UPDATE USER ROLE
    @PatchMapping("/{id}/role")
    public ResponseEntity<UserResponse> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRoleRequest request) {

        return ResponseEntity.ok(
                userManagementService.updateUserRole(
                        id,
                        request.getRole()
                )
        );
    }
}
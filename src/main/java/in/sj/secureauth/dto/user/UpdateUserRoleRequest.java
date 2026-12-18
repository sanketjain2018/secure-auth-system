package in.sj.secureauth.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class UpdateUserRoleRequest {

    @NotBlank(message = "Role is required")
    @Pattern(
        regexp = "USER|ADMIN",
        message = "Role must be USER or ADMIN"
    )
    private String role;

    public UpdateUserRoleRequest() {
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
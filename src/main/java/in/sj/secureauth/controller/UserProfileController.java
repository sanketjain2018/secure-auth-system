package in.sj.secureauth.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserProfileController {

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getUserProfile(
            @AuthenticationPrincipal Jwt jwt) {

        Map<String, Object> profile = Map.of(
                "userId", jwt.getClaim("userId"),
                "email", jwt.getSubject(),
                "role", jwt.getClaim("role"),
                "message", "Profile accessed successfully"
        );

        return ResponseEntity.ok(profile);
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, String>> userDashboard() {

        return ResponseEntity.ok(
                Map.of(
                    "role", "USER",
                    "message", "Welcome to User Dashboard"
                )
        );
    }
}
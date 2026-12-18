package in.sj.secureauth.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, String>> adminDashboard() {

        return ResponseEntity.ok(
                Map.of(
                    "role", "ADMIN",
                    "message", "Welcome to Admin Dashboard"
                )
        );
    }
}
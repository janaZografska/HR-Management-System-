package com.h4h.employeeportal.portal;

import com.h4h.employeeportal.employee.core.model.User;
import jakarta.servlet.http.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.*;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager manager;
    private final HttpSessionSecurityContextRepository repository;
    private final AccessService access;

    public record Login(@NotBlank String username, @NotBlank String password) {}

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken());
    }

    @PostMapping("/login")
    public Map<String, Object> login(
            @Valid @RequestBody Login login, HttpServletRequest request, HttpServletResponse response) {
        var auth = manager.authenticate(new UsernamePasswordAuthenticationToken(login.username(), login.password()));
        if (request.getSession(false) != null) request.changeSessionId();
        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);
        repository.saveContext(context, request, response);
        return me();
    }

    @GetMapping("/me")
    public Map<String, Object> me() {
        User u = access.user();
        var result = new LinkedHashMap<String, Object>();
        result.put("id", u.getUuid());
        result.put("username", u.getUsername());
        result.put("roles", access.roles(u));
        access.employee().ifPresent(e -> {
            result.put("employeeId", e.getUuid());
            result.put("name", e.getFirstName() + " " + e.getLastName());
        });
        return result;
    }
}

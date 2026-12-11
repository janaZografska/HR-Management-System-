package com.h4h.employeeportal.portal;

import com.h4h.employeeportal.employee.core.enumeration.*;
import com.h4h.employeeportal.employee.core.model.*;
import com.h4h.employeeportal.employee.core.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AccessService {
    private final UserRepository users;
    private final EmployeeRepository employees;
    private final PolicyService policy;

    public User user() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) throw new AccessDeniedException("Please sign in.");
        return users.findByUsername(auth.getName())
                .filter(u -> u.getStatus() == UserStatusEnum.ACTIVE)
                .orElseThrow(() -> new AccessDeniedException("Account is unavailable."));
    }

    public Set<UserRoleEnum> roles(User user) {
        var roles = new HashSet<UserRoleEnum>(user.getAdditionalRoles());
        roles.add(user.getRole());
        return roles;
    }

    public boolean has(UserRoleEnum role) {
        return roles(user()).contains(role);
    }

    public boolean hr() {
        var r = roles(user());
        return r.contains(UserRoleEnum.ADMIN) || r.contains(UserRoleEnum.HR);
    }

    public void requireHr() {
        if (!hr()) throw new AccessDeniedException("HR access is required.");
    }

    public void requireAdmin() {
        if (!has(UserRoleEnum.ADMIN)) throw new AccessDeniedException("Administrator access is required.");
    }

    public Optional<Employee> employee() {
        return employees.findByUserUuid(user().getUuid()).filter(e -> e.getStatus() == EmployeeStatusEnum.ACTIVE);
    }

    public Employee ownEmployee() {
        return employee()
                .orElseThrow(() -> new AccessDeniedException(
                        "Your account must be linked to an active employee. Contact an administrator."));
    }

    public void requireOwnerOrHr(UUID id) {
        if (!hr() && !ownEmployee().getUuid().equals(id))
            throw new AccessDeniedException("This is not your employee record.");
    }

    public boolean canApprove(Employee employee) {
        var own = employee();
        if (own.isPresent() && own.get().getUuid().equals(employee.getUuid())) return false;
        var mode = policy.get().getApprovalPolicy();
        boolean manager = has(UserRoleEnum.MANAGER)
                && own.isPresent()
                && own.get().getUuid().equals(employee.getApproverUuid());
        return switch (mode) {
            case "HR_ONLY" -> hr();
            case "MANAGER_ONLY" -> manager;
            default -> hr() || manager;
        };
    }

    public void requireApprover(UUID id) {
        var target = employees
                .findById(id)
                .filter(e -> e.getStatus() == EmployeeStatusEnum.ACTIVE)
                .orElseThrow(() -> new AccessDeniedException("Employee is unavailable."));
        if (!canApprove(target))
            throw new AccessDeniedException(
                    "You cannot approve your own request or requests outside your approval scope.");
    }
}

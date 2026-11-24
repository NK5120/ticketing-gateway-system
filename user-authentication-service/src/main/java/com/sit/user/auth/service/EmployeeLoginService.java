package com.sit.user.auth.service;

import java.util.List;
import java.util.Set;

import com.sit.common.models.EmployeeLoginVO;

public interface EmployeeLoginService {

    // --- Core CRUD Operations ---

    EmployeeLoginVO createEmployeeLogin(EmployeeLoginVO loginVO);

    EmployeeLoginVO getLoginById(Long loginId);

    EmployeeLoginVO getLoginByEmployeeId(Long employeeId);

    EmployeeLoginVO getLoginByUsername(String username);

    List<EmployeeLoginVO> getAllLogins();

    void deleteLogin(Long loginId);

    // --- Account Status & Security Operations ---

    EmployeeLoginVO updateAccountStatus(Long loginId, boolean enabled);

    EmployeeLoginVO unlockAccount(Long loginId);

    void changePassword(Long loginId, String currentPassword, String newPassword);

    void resetPasswordByAdmin(Long loginId, String temporaryPassword);

    // --- Role Management Operations ---

    EmployeeLoginVO assignRoles(Long loginId, Set<String> roleNames);

    EmployeeLoginVO removeRole(Long loginId, String roleName);

    // --- Internal Authentication Audit Hooks (Called during Login Flow) ---

    void recordSuccessfulLogin(String usernameOrEmail, String clientIp);

    void recordFailedLoginAttempt(String usernameOrEmail);
}

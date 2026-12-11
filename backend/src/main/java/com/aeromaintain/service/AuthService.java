package com.aeromaintain.service;

import com.aeromaintain.dto.AeroDtos.*;
import java.util.List;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthUserDto currentProfile();
    String requestPasswordReset(String email);
    void completePasswordReset(PasswordResetRequest request);
    List<AuthUserDto> listUsers();
    AuthUserDto createUser(CreateUserRequest request);
    AuthUserDto updateUser(Long id, UpdateUserRequest request);
    List<OrganizationDto> listOrganizations();
}

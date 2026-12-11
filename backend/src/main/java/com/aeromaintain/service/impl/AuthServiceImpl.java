package com.aeromaintain.service.impl;

import com.aeromaintain.dto.AeroDtos.*;
import com.aeromaintain.entity.IdentityOrgEntities.*;
import com.aeromaintain.exception.AeroExceptions.*;
import com.aeromaintain.mapper.AeroMapper;
import com.aeromaintain.repository.AeroRepositories.*;
import com.aeromaintain.security.JwtTokenProvider;
import com.aeromaintain.service.AuthService;
import com.aeromaintain.util.AuditHelper;
import com.aeromaintain.validation.AeroValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authManager;
    private final UserRepo userRepo;
    private final RoleRepo roleRepo;
    private final OrganizationRepo orgRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditHelper auditHelper;
    private final AeroValidators validators;

    @Override
    public AuthResponse login(LoginRequest req) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        UserEntity user = userRepo.findByEmail(req.email()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        List<String> roles = user.getRoles().stream().map(r -> r.getName().name()).sorted().toList();
        String token = jwtTokenProvider.generateToken(user.getEmail(), roles);
        auditHelper.record("USER_LOGIN", "USER", user.getId().toString(), null, "Authenticated " + roles);
        return new AuthResponse(token, AeroMapper.toUserDto(user));
    }

    @Override
    @Transactional(readOnly = true)
    public AuthUserDto currentProfile() {
        return userRepo.findByEmail(validators.currentUsername()).map(AeroMapper::toUserDto)
            .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
    }

    @Override
    public String requestPasswordReset(String email) {
        UserEntity u = userRepo.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String tok = "AERO-RST-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        u.setResetToken(tok);
        u.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30));
        userRepo.save(u);
        auditHelper.record("PASSWORD_RESET_REQUEST", "USER", u.getId().toString(), null, "Token issued");
        return tok;
    }

    @Override
    public void completePasswordReset(PasswordResetRequest req) {
        UserEntity u = userRepo.findByEmail(req.email()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!req.token().equals(u.getResetToken()) || u.getResetTokenExpiry() == null || u.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Invalid or expired password reset token");
        }
        u.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        u.setResetToken(null);
        u.setResetTokenExpiry(null);
        userRepo.save(u);
        auditHelper.record("PASSWORD_RESET", "USER", u.getId().toString(), null, "Password changed");
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthUserDto> listUsers() {
        return userRepo.findAll().stream().map(AeroMapper::toUserDto).toList();
    }

    @Override
    public AuthUserDto createUser(CreateUserRequest req) {
        if (userRepo.existsByEmail(req.email())) {
            throw new ConflictException("User email already exists: " + req.email());
        }
        RoleEntity role = roleRepo.findByName(req.role()).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
        OrganizationEntity org = req.organizationId() != null ? orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Organization not found")) : null;
        UserEntity saved = userRepo.save(UserEntity.builder()
            .fullName(req.fullName()).email(req.email()).passwordHash(passwordEncoder.encode(req.password()))
            .organization(org).active(true).roles(Set.of(role)).build());
        auditHelper.record("CREATE_USER", "USER", saved.getId().toString(), null, saved.getEmail());
        return AeroMapper.toUserDto(saved);
    }

    @Override
    public AuthUserDto updateUser(Long id, UpdateUserRequest req) {
        UserEntity u = userRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String prev = "active=" + u.getActive();
        u.setFullName(req.fullName());
        if (req.active() != null) u.setActive(req.active());
        if (req.organizationId() != null) {
            u.setOrganization(orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Org not found")));
        }
        if (req.role() != null) {
            u.getRoles().clear();
            u.getRoles().add(roleRepo.findByName(req.role()).orElseThrow(() -> new ResourceNotFoundException("Role not found")));
        }
        UserEntity saved = userRepo.save(u);
        auditHelper.record("UPDATE_USER", "USER", id.toString(), prev, "active=" + saved.getActive());
        return AeroMapper.toUserDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizationDto> listOrganizations() {
        return orgRepo.findAll().stream()
            .map(o -> new OrganizationDto(o.getId(), o.getCode(), o.getName(), o.getFacilityLocation(), o.getRegulatoryReference(), o.getActive()))
            .toList();
    }
}

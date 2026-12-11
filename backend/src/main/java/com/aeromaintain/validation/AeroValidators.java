package com.aeromaintain.validation;

import com.aeromaintain.entity.IdentityOrgEntities.UserEntity;
import com.aeromaintain.exception.AeroExceptions.ForbiddenOperationException;
import com.aeromaintain.repository.AeroRepositories.UserRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class AeroValidators {
    private final UserRepo userRepo;

    public String currentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() ? auth.getName() : "system@aeromaintain.demo";
    }

    public boolean isCrossOrgAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;
        return auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_SUPER_ADMIN") || a.getAuthority().equals("ROLE_AUDITOR"));
    }

    public Long resolveOrganizationScope(Long requestedOrgId) {
        if (isCrossOrgAdmin()) return requestedOrgId;
        UserEntity user = userRepo.findByEmail(currentUsername()).orElse(null);
        if (user != null && user.getOrganization() != null) {
            return user.getOrganization().getId();
        }
        return requestedOrgId;
    }

    public void enforceOrganizationAccess(Long targetOrgId) {
        if (targetOrgId == null || isCrossOrgAdmin()) return;
        userRepo.findByEmail(currentUsername()).ifPresent(u -> {
            if (u.getOrganization() != null && !Objects.equals(u.getOrganization().getId(), targetOrgId)) {
                throw new ForbiddenOperationException("Organization data isolation: user belongs to org " + u.getOrganization().getId());
            }
        });
    }
}

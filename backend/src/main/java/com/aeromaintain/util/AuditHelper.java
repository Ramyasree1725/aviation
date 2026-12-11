package com.aeromaintain.util;

import com.aeromaintain.entity.ComplianceFinanceAuditEntities.AuditLogEntity;
import com.aeromaintain.entity.IdentityOrgEntities.UserEntity;
import com.aeromaintain.repository.AeroRepositories.AuditLogRepo;
import com.aeromaintain.repository.AeroRepositories.UserRepo;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Component
@RequiredArgsConstructor
public class AuditHelper {
    private final AuditLogRepo auditLogRepo;
    private final UserRepo userRepo;

    public void record(String action, String entityType, String entityId, String prevVal, String newVal) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String actor = (auth != null && auth.isAuthenticated()) ? auth.getName() : "system@aeromaintain.demo";
        Long actorId = userRepo.findByEmail(actor).map(UserEntity::getId).orElse(null);
        String ip = "local";
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest req = attrs.getRequest();
            ip = req.getRemoteAddr();
        }
        auditLogRepo.save(AuditLogEntity.builder()
            .actorUserId(actorId).actorUsername(actor).action(action)
            .entityType(entityType).entityId(entityId)
            .previousValue(prevVal).updatedValue(newVal).ipAddress(ip).build());
    }
}

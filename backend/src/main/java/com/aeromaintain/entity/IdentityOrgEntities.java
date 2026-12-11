package com.aeromaintain.entity;

import com.aeromaintain.enums.RoleType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public class IdentityOrgEntities {

    @Entity(name = "OrganizationEntity")
    @Table(name = "organizations")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class OrganizationEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(nullable = false, unique = true, length = 30)
        private String code;
        @Column(nullable = false, length = 150)
        private String name;
        @Column(name = "facility_location", nullable = false, length = 180)
        private String facilityLocation;
        @Column(name = "regulatory_reference", length = 120)
        private String regulatoryReference;
        @Column(nullable = false) @Builder.Default
        private Boolean active = true;
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
        @UpdateTimestamp @Column(name = "updated_at", nullable = false)
        private LocalDateTime updatedAt;
    }

    @Entity(name = "RoleEntity")
    @Table(name = "roles")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class RoleEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Enumerated(EnumType.STRING) @Column(nullable = false, unique = true, length = 50)
        private RoleType name;
        @Column(length = 255)
        private String description;
    }

    @Entity(name = "UserEntity")
    @Table(name = "users", indexes = @Index(name = "idx_aero_users_email", columnList = "email"))
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UserEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "full_name", nullable = false, length = 120)
        private String fullName;
        @Column(nullable = false, unique = true, length = 150)
        private String email;
        @Column(name = "password_hash", nullable = false, length = 255)
        private String passwordHash;
        @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "organization_id")
        private OrganizationEntity organization;
        @Column(nullable = false) @Builder.Default
        private Boolean active = true;
        @Column(name = "reset_token", length = 100)
        private String resetToken;
        @Column(name = "reset_token_expiry")
        private LocalDateTime resetTokenExpiry;
        @ManyToMany(fetch = FetchType.EAGER)
        @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
        @Builder.Default
        private Set<RoleEntity> roles = new HashSet<>();
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
        @UpdateTimestamp @Column(name = "updated_at", nullable = false)
        private LocalDateTime updatedAt;
    }

    @Entity(name = "DepartmentEntity")
    @Table(name = "departments")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DepartmentEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(nullable = false, unique = true, length = 30)
        private String code;
        @Column(nullable = false, length = 120)
        private String name;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Column(name = "head_name", length = 120)
        private String headName;
    }
}

package com.aeromaintain.entity;

import com.aeromaintain.entity.FleetMaintenanceEntities.AircraftEntity;
import com.aeromaintain.entity.IdentityOrgEntities.OrganizationEntity;
import com.aeromaintain.entity.SupplyProcurementEntities.SupplierEntity;
import com.aeromaintain.enums.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ComplianceFinanceAuditEntities {

    @Entity(name = "MaintenanceDocumentEntity")
    @Table(name = "maintenance_documents")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MaintenanceDocumentEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "document_code", nullable = false, unique = true, length = 40)
        private String documentCode;
        @Column(nullable = false, length = 200)
        private String title;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 60)
        private DocumentCategory category;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Column(name = "associated_entity_type", nullable = false, length = 60)
        private String associatedEntityType;
        @Column(name = "associated_entity_id", nullable = false)
        private Long associatedEntityId;
        @Column(name = "expiry_date")
        private LocalDate expiryDate;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 40)
        @Builder.Default
        private DocumentStatus status = DocumentStatus.PENDING_REVIEW;
        @Column(name = "uploaded_by", nullable = false, length = 120)
        private String uploadedBy;
        @Column(name = "approved_by", length = 120)
        private String approvedBy;
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
    }

    @Entity(name = "DocumentVersionEntity")
    @Table(name = "document_versions")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DocumentVersionEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "document_id", nullable = false)
        private MaintenanceDocumentEntity document;
        @Column(name = "version_number", nullable = false)
        private Integer versionNumber;
        @Column(name = "file_name", nullable = false, length = 200)
        private String fileName;
        @Column(name = "uploaded_by", nullable = false, length = 120)
        private String uploadedBy;
        @CreationTimestamp @Column(name = "uploaded_at", nullable = false, updatable = false)
        private LocalDateTime uploadedAt;
    }

    @Entity(name = "MaintenanceExpenseEntity")
    @Table(name = "maintenance_expenses")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MaintenanceExpenseEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "expense_code", nullable = false, unique = true, length = 40)
        private String expenseCode;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Column(name = "aircraft_id")
        private Long aircraftId;
        @Column(name = "work_order_id")
        private Long workOrderId;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 40)
        private ExpenseCategory category;
        @Column(nullable = false, precision = 19, scale = 2)
        private BigDecimal amount;
        @Column(name = "expense_date", nullable = false)
        private LocalDate expenseDate;
        @Column(nullable = false, length = 30)
        @Builder.Default
        private String status = "SUBMITTED";
        @Column(length = 300)
        private String description;
    }

    @Entity(name = "InvoiceEntity")
    @Table(name = "invoices")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class InvoiceEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "invoice_number", nullable = false, unique = true, length = 40)
        private String invoiceNumber;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "supplier_id", nullable = false)
        private SupplierEntity supplier;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Column(nullable = false, precision = 19, scale = 2)
        private BigDecimal amount;
        @Column(name = "invoice_date", nullable = false)
        private LocalDate invoiceDate;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
        @Builder.Default
        private InvoiceStatus status = InvoiceStatus.PENDING;
    }

    @Entity(name = "AircraftAvailabilityRecordEntity")
    @Table(name = "aircraft_availability_records")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AircraftAvailabilityRecordEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "aircraft_id", nullable = false)
        private AircraftEntity aircraft;
        @Column(name = "previous_status", length = 40)
        private String previousStatus;
        @Column(name = "new_status", nullable = false, length = 40)
        private String newStatus;
        @Column(name = "external_approval_ref", length = 150)
        private String externalApprovalRef;
        @Column(name = "changed_by", nullable = false, length = 120)
        private String changedBy;
        @CreationTimestamp @Column(name = "changed_at", nullable = false, updatable = false)
        private LocalDateTime changedAt;
    }

    @Entity(name = "QualityAuditEntity")
    @Table(name = "quality_audits")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class QualityAuditEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "audit_code", nullable = false, unique = true, length = 40)
        private String auditCode;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Column(name = "audit_title", nullable = false, length = 200)
        private String auditTitle;
        @Column(name = "scheduled_date", nullable = false)
        private LocalDate scheduledDate;
        @Column(name = "lead_auditor", nullable = false, length = 120)
        private String leadAuditor;
        @Column(name = "regulatory_ref", length = 120)
        private String regulatoryRef;
        @Column(nullable = false, length = 40)
        @Builder.Default
        private String status = "SCHEDULED";
        @Column(name = "findings_summary", length = 600)
        private String findingsSummary;
    }

    @Entity(name = "ComplianceRecordEntity")
    @Table(name = "compliance_records")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ComplianceRecordEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Column(name = "regulatory_reference", nullable = false, length = 120)
        private String regulatoryReference;
        @Column(nullable = false, length = 400)
        private String description;
        @Column(name = "review_date", nullable = false)
        private LocalDate reviewDate;
        @Column(name = "reviewed_by", nullable = false, length = 120)
        private String reviewedBy;
        @Column(nullable = false, length = 40)
        private String status;
    }

    @Entity(name = "NotificationEntity")
    @Table(name = "notifications")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class NotificationEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Column(name = "target_role", length = 50)
        private String targetRole;
        @Column(nullable = false, length = 180)
        private String title;
        @Column(nullable = false, length = 400)
        private String message;
        @Column(nullable = false, length = 50)
        private String category;
        @Column(name = "is_read", nullable = false)
        @Builder.Default
        private Boolean isRead = false;
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
    }

    @Entity(name = "AuditLogEntity")
    @Table(name = "audit_logs")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AuditLogEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "actor_user_id")
        private Long actorUserId;
        @Column(name = "actor_username", nullable = false, length = 150)
        private String actorUsername;
        @Column(nullable = false, length = 80)
        private String action;
        @Column(name = "entity_type", nullable = false, length = 80)
        private String entityType;
        @Column(name = "entity_id", length = 80)
        private String entityId;
        @Column(name = "previous_value", length = 500)
        private String previousValue;
        @Column(name = "updated_value", length = 500)
        private String updatedValue;
        @Column(name = "ip_address", length = 64)
        private String ipAddress;
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
    }
}

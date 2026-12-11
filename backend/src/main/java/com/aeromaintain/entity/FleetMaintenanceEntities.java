package com.aeromaintain.entity;

import com.aeromaintain.entity.IdentityOrgEntities.*;
import com.aeromaintain.enums.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class FleetMaintenanceEntities {

    @Entity(name = "AircraftModelEntity")
    @Table(name = "aircraft_models")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AircraftModelEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "model_code", nullable = false, unique = true, length = 40)
        private String modelCode;
        @Column(nullable = false, length = 100)
        private String manufacturer;
        @Column(name = "model_name", nullable = false, length = 100)
        private String modelName;
        @Column(nullable = false, length = 80)
        private String category;
    }

    @Entity(name = "AircraftEntity")
    @Table(name = "aircraft", uniqueConstraints = @UniqueConstraint(name = "uk_org_reg", columnNames = {"organization_id", "registration_number"}))
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AircraftEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Version
        private Long version;
        @Column(name = "registration_number", nullable = false, length = 40)
        private String registrationNumber;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "model_id", nullable = false)
        private AircraftModelEntity model;
        @Column(name = "serial_number", nullable = false, unique = true, length = 100)
        private String serialNumber;
        @Column(name = "operator_name", nullable = false, length = 150)
        private String operatorName;
        @Column(name = "manufacturing_date", nullable = false)
        private LocalDate manufacturingDate;
        @Column(name = "registration_date", nullable = false)
        private LocalDate registrationDate;
        @Enumerated(EnumType.STRING) @Column(name = "availability_status", nullable = false, length = 40)
        @Builder.Default
        private AircraftAvailabilityStatus availabilityStatus = AircraftAvailabilityStatus.AVAILABLE;
        @Column(name = "assigned_facility", length = 150)
        private String assignedFacility;
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
        @UpdateTimestamp @Column(name = "updated_at", nullable = false)
        private LocalDateTime updatedAt;
    }

    @Entity(name = "AircraftComponentEntity")
    @Table(name = "aircraft_components")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AircraftComponentEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "part_number", nullable = false, length = 80)
        private String partNumber;
        @Column(name = "serial_number", nullable = false, unique = true, length = 100)
        private String serialNumber;
        @Column(name = "component_category", nullable = false, length = 80)
        private String componentCategory;
        @Column(nullable = false, length = 100)
        private String manufacturer;
        @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "aircraft_id")
        private AircraftEntity aircraft;
        @Column(name = "install_record_ref", length = 80)
        private String installRecordRef;
        @Column(name = "removal_record_ref", length = 80)
        private String removalRecordRef;
        @Column(name = "document_reference", length = 120)
        private String documentReference;
        @Column(name = "admin_status", nullable = false, length = 40)
        @Builder.Default
        private String adminStatus = "INSTALLED";
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
        @UpdateTimestamp @Column(name = "updated_at", nullable = false)
        private LocalDateTime updatedAt;
    }

    @Entity(name = "ComponentHistoryEntity")
    @Table(name = "component_history")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ComponentHistoryEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "component_id", nullable = false)
        private AircraftComponentEntity component;
        @Column(name = "aircraft_id")
        private Long aircraftId;
        @Column(name = "event_type", nullable = false, length = 40)
        private String eventType;
        @Column(name = "reference_code", nullable = false, length = 80)
        private String referenceCode;
        @Column(name = "recorded_by", nullable = false, length = 120)
        private String recordedBy;
        @Column(length = 400)
        private String notes;
        @CreationTimestamp @Column(name = "event_at", nullable = false, updatable = false)
        private LocalDateTime eventAt;
    }

    @Entity(name = "MaintenanceScheduleEntity")
    @Table(name = "maintenance_schedules")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MaintenanceScheduleEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "schedule_code", nullable = false, unique = true, length = 40)
        private String scheduleCode;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "aircraft_id", nullable = false)
        private AircraftEntity aircraft;
        @Column(name = "planned_date", nullable = false)
        private LocalDate plannedDate;
        @Column(name = "task_reference", nullable = false, length = 150)
        private String taskReference;
        @Column(name = "approved_doc_reference", nullable = false, length = 150)
        private String approvedDocReference;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
        private PriorityLevel priority;
        @Column(nullable = false, length = 40)
        @Builder.Default
        private String status = "SCHEDULED";
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
    }

    @Entity(name = "MaintenanceRequestEntity")
    @Table(name = "maintenance_requests")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class MaintenanceRequestEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "request_number", nullable = false, unique = true, length = 40)
        private String requestNumber;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "aircraft_id", nullable = false)
        private AircraftEntity aircraft;
        @Column(nullable = false, length = 80)
        private String category;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
        private PriorityLevel priority;
        @Column(nullable = false, length = 500)
        private String description;
        @Column(name = "approved_doc_ref", length = 150)
        private String approvedDocRef;
        @Column(name = "requested_by", nullable = false, length = 120)
        private String requestedBy;
        @Column(nullable = false, length = 40)
        @Builder.Default
        private String status = "SUBMITTED";
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
    }

    @Entity(name = "WorkOrderEntity")
    @Table(name = "work_orders")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class WorkOrderEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Version
        private Long version;
        @Column(name = "work_order_number", nullable = false, unique = true, length = 40)
        private String workOrderNumber;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "aircraft_id", nullable = false)
        private AircraftEntity aircraft;
        @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "request_id")
        private MaintenanceRequestEntity request;
        @Column(nullable = false, length = 80)
        private String category;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
        private PriorityLevel priority;
        @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "department_id")
        private DepartmentEntity department;
        @Column(name = "planned_start_date", nullable = false)
        private LocalDate plannedStartDate;
        @Column(name = "planned_completion_date", nullable = false)
        private LocalDate plannedCompletionDate;
        @Column(name = "actual_completion_date")
        private LocalDate actualCompletionDate;
        @Column(nullable = false, length = 600)
        private String description;
        @Column(name = "supporting_doc_ref", length = 200)
        private String supportingDocRef;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 40)
        @Builder.Default
        private WorkOrderStatus status = WorkOrderStatus.SUBMITTED;
        @Column(name = "approved_by", length = 120)
        private String approvedBy;
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
        @UpdateTimestamp @Column(name = "updated_at", nullable = false)
        private LocalDateTime updatedAt;
    }

    @Entity(name = "WorkOrderAssignmentEntity")
    @Table(name = "work_order_assignments")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class WorkOrderAssignmentEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "work_order_id", nullable = false)
        private WorkOrderEntity workOrder;
        @Column(name = "employee_id", nullable = false)
        private Long employeeId;
        @Column(name = "assigned_role", length = 80)
        private String assignedRole;
        @Column(name = "progress_notes", length = 400)
        private String progressNotes;
        @CreationTimestamp @Column(name = "assigned_at", nullable = false, updatable = false)
        private LocalDateTime assignedAt;
    }
}

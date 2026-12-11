package com.aeromaintain.entity;

import com.aeromaintain.entity.FleetMaintenanceEntities.*;
import com.aeromaintain.entity.IdentityOrgEntities.*;
import com.aeromaintain.enums.*;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class WorkforceInspectionEntities {

    @Entity(name = "InspectionEntity")
    @Table(name = "inspections")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class InspectionEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "inspection_ref", nullable = false, unique = true, length = 40)
        private String inspectionRef;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "aircraft_id", nullable = false)
        private AircraftEntity aircraft;
        @Column(nullable = false, length = 80)
        private String category;
        @Column(name = "scheduled_date", nullable = false)
        private LocalDate scheduledDate;
        @Column(name = "assigned_inspector", nullable = false, length = 120)
        private String assignedInspector;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 40)
        @Builder.Default
        private InspectionStatus status = InspectionStatus.SCHEDULED;
        @Column(name = "document_reference", length = 150)
        private String documentReference;
        @Column(name = "reviewed_by", length = 120)
        private String reviewedBy;
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
    }

    @Entity(name = "InspectionFindingEntity")
    @Table(name = "inspection_findings")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class InspectionFindingEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "inspection_id", nullable = false)
        private InspectionEntity inspection;
        @Column(name = "finding_summary", nullable = false, length = 500)
        private String findingSummary;
        @Enumerated(EnumType.STRING) @Column(nullable = false, length = 30)
        private PriorityLevel severity;
        @Column(name = "recorded_by", nullable = false, length = 120)
        private String recordedBy;
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
    }

    @Entity(name = "CorrectiveActionEntity")
    @Table(name = "corrective_actions")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CorrectiveActionEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER) @JoinColumn(name = "inspection_id")
        private InspectionEntity inspection;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Column(nullable = false, length = 200)
        private String title;
        @Column(name = "assigned_to", nullable = false, length = 120)
        private String assignedTo;
        @Column(name = "due_date", nullable = false)
        private LocalDate dueDate;
        @Column(nullable = false, length = 40)
        @Builder.Default
        private String status = "OPEN";
        @Column(name = "completion_notes", length = 400)
        private String completionNotes;
    }

    @Entity(name = "EmployeeEntity")
    @Table(name = "employees")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class EmployeeEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @Column(name = "employee_code", nullable = false, unique = true, length = 40)
        private String employeeCode;
        @Column(name = "full_name", nullable = false, length = 150)
        private String fullName;
        @Column(nullable = false, unique = true, length = 150)
        private String email;
        @Column(length = 30)
        private String phone;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "department_id", nullable = false)
        private DepartmentEntity department;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "organization_id", nullable = false)
        private OrganizationEntity organization;
        @Column(nullable = false, length = 100)
        private String designation;
        @Column(name = "employment_status", nullable = false, length = 30)
        @Builder.Default
        private String employmentStatus = "ACTIVE";
        @Column(name = "joining_date", nullable = false)
        private LocalDate joiningDate;
        @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false)
        private LocalDateTime createdAt;
    }

    @Entity(name = "EmployeeQualificationEntity")
    @Table(name = "employee_qualifications")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class EmployeeQualificationEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "employee_id", nullable = false)
        private EmployeeEntity employee;
        @Column(name = "qualification_name", nullable = false, length = 150)
        private String qualificationName;
        @Column(name = "authorization_ref", nullable = false, length = 100)
        private String authorizationRef;
        @Column(name = "expiry_date", nullable = false)
        private LocalDate expiryDate;
        @Column(name = "verified_by_authority", nullable = false)
        @Builder.Default
        private Boolean verifiedByAuthority = false;
    }

    @Entity(name = "EmployeeTrainingEntity")
    @Table(name = "employee_training")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class EmployeeTrainingEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "employee_id", nullable = false)
        private EmployeeEntity employee;
        @Column(name = "course_title", nullable = false, length = 180)
        private String courseTitle;
        @Column(name = "completed_date", nullable = false)
        private LocalDate completedDate;
        @Column(name = "certificate_ref", length = 100)
        private String certificateRef;
    }

    @Entity(name = "AttendanceEntity")
    @Table(name = "attendance")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class AttendanceEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "employee_id", nullable = false)
        private EmployeeEntity employee;
        @Column(name = "attendance_date", nullable = false)
        private LocalDate attendanceDate;
        @Column(nullable = false, length = 30)
        private String status;
        @Column(name = "hours_worked", precision = 5, scale = 2)
        private BigDecimal hoursWorked;
    }

    @Entity(name = "ShiftEntity")
    @Table(name = "shifts")
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ShiftEntity {
        @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        @ManyToOne(fetch = FetchType.EAGER, optional = false) @JoinColumn(name = "employee_id", nullable = false)
        private EmployeeEntity employee;
        @Column(name = "shift_date", nullable = false)
        private LocalDate shiftDate;
        @Column(name = "shift_code", nullable = false, length = 30)
        private String shiftCode;
        @Column(nullable = false, length = 120)
        private String facility;
    }
}

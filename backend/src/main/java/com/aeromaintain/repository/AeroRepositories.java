package com.aeromaintain.repository;

import com.aeromaintain.entity.ComplianceFinanceAuditEntities.*;
import com.aeromaintain.entity.FleetMaintenanceEntities.*;
import com.aeromaintain.entity.IdentityOrgEntities.*;
import com.aeromaintain.entity.SupplyProcurementEntities.*;
import com.aeromaintain.entity.WorkforceInspectionEntities.*;
import com.aeromaintain.enums.RoleType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class AeroRepositories {
    public interface OrganizationRepo extends JpaRepository<OrganizationEntity, Long> {
        boolean existsByCode(String code);
    }
    public interface RoleRepo extends JpaRepository<RoleEntity, Long> {
        Optional<RoleEntity> findByName(RoleType name);
    }
    public interface UserRepo extends JpaRepository<UserEntity, Long> {
        Optional<UserEntity> findByEmail(String email);
        boolean existsByEmail(String email);
    }
    public interface DepartmentRepo extends JpaRepository<DepartmentEntity, Long> {
        List<DepartmentEntity> findByOrganizationId(Long orgId);
    }
    public interface AircraftModelRepo extends JpaRepository<AircraftModelEntity, Long> {}
    public interface AircraftRepo extends JpaRepository<AircraftEntity, Long> {
        boolean existsByOrganizationIdAndRegistrationNumber(Long orgId, String regNo);
        boolean existsBySerialNumber(String serial);
        List<AircraftEntity> findByOrganizationId(Long orgId);
        Page<AircraftEntity> findByOrganizationId(Long orgId, Pageable pageable);
    }
    public interface AircraftComponentRepo extends JpaRepository<AircraftComponentEntity, Long> {
        boolean existsBySerialNumber(String serial);
        List<AircraftComponentEntity> findByAircraftId(Long aircraftId);
    }
    public interface ComponentHistoryRepo extends JpaRepository<ComponentHistoryEntity, Long> {
        List<ComponentHistoryEntity> findByComponentIdOrderByEventAtDesc(Long compId);
    }
    public interface MaintenanceScheduleRepo extends JpaRepository<MaintenanceScheduleEntity, Long> {
        List<MaintenanceScheduleEntity> findByAircraftOrganizationId(Long orgId);
    }
    public interface MaintenanceRequestRepo extends JpaRepository<MaintenanceRequestEntity, Long> {
        List<MaintenanceRequestEntity> findByAircraftOrganizationId(Long orgId);
    }
    public interface WorkOrderRepo extends JpaRepository<WorkOrderEntity, Long> {
        boolean existsByWorkOrderNumber(String num);
        Page<WorkOrderEntity> findByAircraftOrganizationId(Long orgId, Pageable pageable);
        List<WorkOrderEntity> findByAircraftOrganizationId(Long orgId);
    }
    public interface WorkOrderAssignmentRepo extends JpaRepository<WorkOrderAssignmentEntity, Long> {
        List<WorkOrderAssignmentEntity> findByWorkOrderId(Long woId);
    }
    public interface InspectionRepo extends JpaRepository<InspectionEntity, Long> {
        List<InspectionEntity> findByAircraftOrganizationId(Long orgId);
    }
    public interface InspectionFindingRepo extends JpaRepository<InspectionFindingEntity, Long> {
        List<InspectionFindingEntity> findByInspectionId(Long inspId);
    }
    public interface CorrectiveActionRepo extends JpaRepository<CorrectiveActionEntity, Long> {
        List<CorrectiveActionEntity> findByOrganizationId(Long orgId);
    }
    public interface EmployeeRepo extends JpaRepository<EmployeeEntity, Long> {
        boolean existsByEmployeeCode(String code);
        boolean existsByEmail(String email);
        Page<EmployeeEntity> findByOrganizationId(Long orgId, Pageable pageable);
    }
    public interface QualificationRepo extends JpaRepository<EmployeeQualificationEntity, Long> {
        List<EmployeeQualificationEntity> findByExpiryDateBefore(LocalDate date);
    }
    public interface TrainingRepo extends JpaRepository<EmployeeTrainingEntity, Long> {}
    public interface AttendanceRepo extends JpaRepository<AttendanceEntity, Long> {}
    public interface ShiftRepo extends JpaRepository<ShiftEntity, Long> {}
    public interface SparePartCategoryRepo extends JpaRepository<SparePartCategoryEntity, Long> {}
    public interface SupplierRepo extends JpaRepository<SupplierEntity, Long> {
        boolean existsBySupplierCode(String code);
    }
    public interface SparePartRepo extends JpaRepository<SparePartEntity, Long> {
        boolean existsByPartNumber(String partNumber);
    }
    public interface InventoryRepo extends JpaRepository<InventoryEntity, Long> {
        Optional<InventoryEntity> findBySparePartIdAndOrganizationId(Long partId, Long orgId);
        List<InventoryEntity> findByOrganizationId(Long orgId);
    }
    public interface InventoryMovementRepo extends JpaRepository<InventoryMovementEntity, Long> {
        List<InventoryMovementEntity> findTop100ByOrderByCreatedAtDesc();
    }
    public interface PurchaseRequestRepo extends JpaRepository<PurchaseRequestEntity, Long> {
        List<PurchaseRequestEntity> findByOrganizationId(Long orgId);
    }
    public interface PurchaseOrderRepo extends JpaRepository<PurchaseOrderEntity, Long> {
        List<PurchaseOrderEntity> findByOrganizationId(Long orgId);
    }
    public interface GoodsReceiptRepo extends JpaRepository<GoodsReceiptEntity, Long> {}
    public interface DocumentRepo extends JpaRepository<MaintenanceDocumentEntity, Long> {
        List<MaintenanceDocumentEntity> findByOrganizationId(Long orgId);
    }
    public interface DocumentVersionRepo extends JpaRepository<DocumentVersionEntity, Long> {}
    public interface ExpenseRepo extends JpaRepository<MaintenanceExpenseEntity, Long> {
        List<MaintenanceExpenseEntity> findByOrganizationId(Long orgId);
    }
    public interface InvoiceRepo extends JpaRepository<InvoiceEntity, Long> {
        List<InvoiceEntity> findByOrganizationId(Long orgId);
    }
    public interface AvailabilityRecordRepo extends JpaRepository<AircraftAvailabilityRecordEntity, Long> {
        List<AircraftAvailabilityRecordEntity> findByAircraftIdOrderByChangedAtDesc(Long aircraftId);
    }
    public interface QualityAuditRepo extends JpaRepository<QualityAuditEntity, Long> {
        List<QualityAuditEntity> findByOrganizationId(Long orgId);
    }
    public interface ComplianceRecordRepo extends JpaRepository<ComplianceRecordEntity, Long> {
        List<ComplianceRecordEntity> findByOrganizationId(Long orgId);
    }
    public interface NotificationRepo extends JpaRepository<NotificationEntity, Long> {
        List<NotificationEntity> findByOrganizationIdOrderByCreatedAtDesc(Long orgId);
    }
    public interface AuditLogRepo extends JpaRepository<AuditLogEntity, Long> {
        List<AuditLogEntity> findTop150ByOrderByCreatedAtDesc();
    }
}

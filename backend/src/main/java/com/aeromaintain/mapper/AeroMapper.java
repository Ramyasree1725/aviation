package com.aeromaintain.mapper;

import com.aeromaintain.dto.AeroDtos.*;
import com.aeromaintain.entity.ComplianceFinanceAuditEntities.*;
import com.aeromaintain.entity.FleetMaintenanceEntities.*;
import com.aeromaintain.entity.IdentityOrgEntities.*;
import com.aeromaintain.entity.SupplyProcurementEntities.*;
import com.aeromaintain.entity.WorkforceInspectionEntities.*;

import java.time.LocalDate;

public class AeroMapper {
    public static AuthUserDto toUserDto(UserEntity u) {
        return new AuthUserDto(
            u.getId(), u.getFullName(), u.getEmail(),
            u.getRoles().stream().map(r -> r.getName().name()).sorted().toList(),
            u.getOrganization() != null ? u.getOrganization().getId() : null,
            u.getOrganization() != null ? u.getOrganization().getName() : "All Organizations",
            u.getActive()
        );
    }

    public static AircraftDto toAircraftDto(AircraftEntity a) {
        return new AircraftDto(a.getId(), a.getRegistrationNumber(), a.getOrganization().getId(), a.getOrganization().getName(),
            a.getModel().getId(), a.getModel().getModelName(), a.getModel().getManufacturer(), a.getSerialNumber(),
            a.getOperatorName(), a.getManufacturingDate(), a.getRegistrationDate(), a.getAvailabilityStatus(), a.getAssignedFacility());
    }

    public static ComponentDto toComponentDto(AircraftComponentEntity c) {
        return new ComponentDto(c.getId(), c.getPartNumber(), c.getSerialNumber(), c.getComponentCategory(), c.getManufacturer(),
            c.getAircraft() != null ? c.getAircraft().getId() : null,
            c.getAircraft() != null ? c.getAircraft().getRegistrationNumber() : "UNASSIGNED",
            c.getInstallRecordRef(), c.getRemovalRecordRef(), c.getDocumentReference(), c.getAdminStatus());
    }

    public static ScheduleDto toScheduleDto(MaintenanceScheduleEntity s) {
        return new ScheduleDto(s.getId(), s.getScheduleCode(), s.getAircraft().getId(), s.getAircraft().getRegistrationNumber(),
            s.getPlannedDate(), s.getTaskReference(), s.getApprovedDocReference(), s.getPriority(), s.getStatus());
    }

    public static MaintenanceRequestDto toMaintRequestDto(MaintenanceRequestEntity m) {
        return new MaintenanceRequestDto(m.getId(), m.getRequestNumber(), m.getAircraft().getId(), m.getAircraft().getRegistrationNumber(),
            m.getCategory(), m.getPriority(), m.getDescription(), m.getApprovedDocRef(), m.getRequestedBy(), m.getStatus(), m.getCreatedAt());
    }

    public static WorkOrderDto toWorkOrderDto(WorkOrderEntity w) {
        return new WorkOrderDto(w.getId(), w.getWorkOrderNumber(), w.getAircraft().getId(), w.getAircraft().getRegistrationNumber(),
            w.getAircraft().getOrganization().getId(), w.getCategory(), w.getPriority(),
            w.getDepartment() != null ? w.getDepartment().getName() : "Line Maintenance",
            w.getPlannedStartDate(), w.getPlannedCompletionDate(), w.getActualCompletionDate(),
            w.getDescription(), w.getSupportingDocRef(), w.getStatus(), w.getApprovedBy());
    }

    public static InspectionDto toInspectionDto(InspectionEntity i) {
        return new InspectionDto(i.getId(), i.getInspectionRef(), i.getAircraft().getId(), i.getAircraft().getRegistrationNumber(),
            i.getCategory(), i.getScheduledDate(), i.getAssignedInspector(), i.getStatus(), i.getDocumentReference(), i.getReviewedBy());
    }

    public static EmployeeDto toEmployeeDto(EmployeeEntity e) {
        return new EmployeeDto(e.getId(), e.getEmployeeCode(), e.getFullName(), e.getEmail(), e.getPhone(),
            e.getDepartment().getName(), e.getOrganization().getId(), e.getDesignation(), e.getEmploymentStatus(), e.getJoiningDate());
    }

    public static QualificationDto toQualificationDto(EmployeeQualificationEntity q) {
        return new QualificationDto(q.getId(), q.getEmployee().getId(), q.getEmployee().getFullName(),
            q.getQualificationName(), q.getAuthorizationRef(), q.getExpiryDate(), q.getVerifiedByAuthority(),
            q.getExpiryDate().isBefore(LocalDate.now()));
    }

    public static SparePartDto toSparePartDto(SparePartEntity p) {
        return new SparePartDto(p.getId(), p.getPartNumber(), p.getPartName(), p.getManufacturer(), p.getSerialNumber(),
            p.getCategory().getName(), p.getUnitOfMeasure(), p.getUnitCost(), p.getReorderLevel(), p.getStorageLocation(), p.getDocumentationRef());
    }

    public static InventoryDto toInventoryDto(InventoryEntity i) {
        return new InventoryDto(i.getId(), i.getSparePart().getId(), i.getSparePart().getPartNumber(), i.getSparePart().getPartName(),
            i.getOrganization().getId(), i.getQuantityAvailable(), i.getQuantityReserved(), i.getSparePart().getReorderLevel(),
            i.getSparePart().getUnitCost(), i.getQuantityAvailable() <= i.getSparePart().getReorderLevel());
    }

    public static SupplierDto toSupplierDto(SupplierEntity s) {
        return new SupplierDto(s.getId(), s.getSupplierCode(), s.getSupplierName(), s.getCompanyName(),
            s.getContactPerson(), s.getEmail(), s.getPhone(), s.getAddress(), s.getStatus(), s.getSupportingDocRef());
    }

    public static PurchaseRequestDto toPrDto(PurchaseRequestEntity pr) {
        return new PurchaseRequestDto(pr.getId(), pr.getPrNumber(), pr.getOrganization().getId(),
            pr.getRequestedBy(), pr.getApprovedBy(), pr.getStatus(), pr.getNotes(), pr.getCreatedAt());
    }

    public static PurchaseOrderDto toPoDto(PurchaseOrderEntity po) {
        return new PurchaseOrderDto(po.getId(), po.getPoNumber(), po.getSupplier().getId(), po.getSupplier().getCompanyName(),
            po.getOrganization().getId(), po.getStatus(), po.getTotalAmount(), po.getApprovedBy(),
            po.getItems().stream().map(i -> new PurchaseOrderItemDto(i.getId(), i.getSparePart().getId(), i.getSparePart().getPartNumber(), i.getSparePart().getPartName(), i.getOrderedQty(), i.getReceivedQty(), i.getUnitPrice())).toList(),
            po.getCreatedAt());
    }

    public static DocumentDto toDocumentDto(MaintenanceDocumentEntity d) {
        return new DocumentDto(d.getId(), d.getDocumentCode(), d.getTitle(), d.getCategory(), d.getOrganization().getId(),
            d.getAssociatedEntityType(), d.getAssociatedEntityId(), d.getExpiryDate(), d.getStatus(), d.getUploadedBy(), d.getApprovedBy());
    }

    public static ExpenseDto toExpenseDto(MaintenanceExpenseEntity e) {
        return new ExpenseDto(e.getId(), e.getExpenseCode(), e.getOrganization().getId(), e.getAircraftId(),
            e.getWorkOrderId(), e.getCategory(), e.getAmount(), e.getExpenseDate(), e.getStatus(), e.getDescription());
    }

    public static AuditLogDto toAuditDto(AuditLogEntity a) {
        return new AuditLogDto(a.getId(), a.getActorUserId(), a.getActorUsername(), a.getAction(), a.getEntityType(),
            a.getEntityId(), a.getPreviousValue(), a.getUpdatedValue(), a.getIpAddress(), a.getCreatedAt());
    }
}

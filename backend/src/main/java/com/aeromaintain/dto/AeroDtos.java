package com.aeromaintain.dto;

import com.aeromaintain.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AeroDtos {
    public record ApiResponse<T>(boolean success, String message, T data) {
        public static <T> ApiResponse<T> ok(T data) { return new ApiResponse<>(true, "OK", data); }
        public static <T> ApiResponse<T> ok(String msg, T data) { return new ApiResponse<>(true, msg, data); }
    }

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record AuthUserDto(Long id, String fullName, String email, List<String> roles, Long organizationId, String organizationName, Boolean active) {}
    public record AuthResponse(String accessToken, AuthUserDto user) {}
    public record CreateUserRequest(@NotBlank String fullName, @NotBlank @Email String email, @NotBlank @Size(min = 6) String password, @NotNull RoleType role, Long organizationId) {}
    public record UpdateUserRequest(@NotBlank String fullName, RoleType role, Long organizationId, Boolean active) {}
    public record PasswordResetRequest(@NotBlank @Email String email, @NotBlank String token, @NotBlank @Size(min = 6) String newPassword) {}

    public record OrganizationDto(Long id, String code, String name, String facilityLocation, String regulatoryReference, Boolean active) {}
    public record DepartmentDto(Long id, String code, String name, Long organizationId, String headName) {}
    public record AircraftModelDto(Long id, String modelCode, String manufacturer, String modelName, String category) {}

    public record AircraftRequest(@NotBlank String registrationNumber, @NotNull Long organizationId, @NotNull Long modelId, @NotBlank String serialNumber, @NotBlank String operatorName, @NotNull LocalDate manufacturingDate, @NotNull LocalDate registrationDate, String assignedFacility) {}
    public record AircraftDto(Long id, String registrationNumber, Long organizationId, String organizationName, Long modelId, String modelName, String manufacturer, String serialNumber, String operatorName, LocalDate manufacturingDate, LocalDate registrationDate, AircraftAvailabilityStatus availabilityStatus, String assignedFacility) {}

    public record ComponentRequest(@NotBlank String partNumber, @NotBlank String serialNumber, @NotBlank String componentCategory, @NotBlank String manufacturer, Long aircraftId, String installRecordRef, String documentReference) {}
    public record ComponentDto(Long id, String partNumber, String serialNumber, String componentCategory, String manufacturer, Long aircraftId, String aircraftReg, String installRecordRef, String removalRecordRef, String documentReference, String adminStatus) {}
    public record ComponentHistoryDto(Long id, Long componentId, Long aircraftId, String eventType, String referenceCode, String recordedBy, String notes, LocalDateTime eventAt) {}

    public record ScheduleCreate(@NotNull Long aircraftId, @NotNull LocalDate plannedDate, @NotBlank String taskReference, @NotBlank String approvedDocReference, @NotNull PriorityLevel priority) {}
    public record ScheduleDto(Long id, String scheduleCode, Long aircraftId, String aircraftReg, LocalDate plannedDate, String taskReference, String approvedDocReference, PriorityLevel priority, String status) {}

    public record MaintenanceRequestCreate(@NotNull Long aircraftId, @NotBlank String category, @NotNull PriorityLevel priority, @NotBlank String description, String approvedDocRef) {}
    public record MaintenanceRequestDto(Long id, String requestNumber, Long aircraftId, String aircraftReg, String category, PriorityLevel priority, String description, String approvedDocRef, String requestedBy, String status, LocalDateTime createdAt) {}

    public record WorkOrderCreate(@NotNull Long aircraftId, Long requestId, @NotBlank String category, @NotNull PriorityLevel priority, Long departmentId, @NotNull LocalDate plannedStartDate, @NotNull LocalDate plannedCompletionDate, @NotBlank String description, String supportingDocRef) {}
    public record WorkOrderAssignRequest(@NotNull Long employeeId, String assignedRole, String progressNotes) {}
    public record WorkOrderDto(Long id, String workOrderNumber, Long aircraftId, String aircraftReg, Long organizationId, String category, PriorityLevel priority, String departmentName, LocalDate plannedStartDate, LocalDate plannedCompletionDate, LocalDate actualCompletionDate, String description, String supportingDocRef, WorkOrderStatus status, String approvedBy) {}

    public record InspectionCreate(@NotNull Long aircraftId, @NotBlank String category, @NotNull LocalDate scheduledDate, @NotBlank String assignedInspector, String documentReference) {}
    public record InspectionDto(Long id, String inspectionRef, Long aircraftId, String aircraftReg, String category, LocalDate scheduledDate, String assignedInspector, InspectionStatus status, String documentReference, String reviewedBy) {}
    public record InspectionFindingCreate(@NotBlank String findingSummary, @NotNull PriorityLevel severity) {}
    public record CorrectiveActionCreate(Long inspectionId, @NotNull Long organizationId, @NotBlank String title, @NotBlank String assignedTo, @NotNull LocalDate dueDate) {}
    public record CorrectiveActionDto(Long id, Long inspectionId, Long organizationId, String title, String assignedTo, LocalDate dueDate, String status, String completionNotes) {}

    public record EmployeeCreate(@NotBlank String employeeCode, @NotBlank String fullName, @NotBlank @Email String email, String phone, @NotNull Long departmentId, @NotNull Long organizationId, @NotBlank String designation, @NotNull LocalDate joiningDate) {}
    public record EmployeeDto(Long id, String employeeCode, String fullName, String email, String phone, String departmentName, Long organizationId, String designation, String employmentStatus, LocalDate joiningDate) {}
    public record QualificationDto(Long id, Long employeeId, String employeeName, String qualificationName, String authorizationRef, LocalDate expiryDate, Boolean verifiedByAuthority, boolean expired) {}

    public record SparePartCreate(@NotBlank String partNumber, @NotBlank String partName, @NotBlank String manufacturer, String serialNumber, @NotNull Long categoryId, @NotBlank String unitOfMeasure, @NotNull @DecimalMin("0.01") BigDecimal unitCost, @NotNull @Min(0) Integer reorderLevel, @NotBlank String storageLocation, Long supplierId, String documentationRef) {}
    public record SparePartDto(Long id, String partNumber, String partName, String manufacturer, String serialNumber, String categoryName, String unitOfMeasure, BigDecimal unitCost, Integer reorderLevel, String storageLocation, String documentationRef) {}
    public record StockAdjustRequest(@NotNull Long sparePartId, @NotNull Long organizationId, @NotNull StockMovementType movementType, @NotNull Integer quantityDelta, String referenceCode, String notes) {}
    public record InventoryDto(Long id, Long sparePartId, String partNumber, String partName, Long organizationId, Integer quantityAvailable, Integer quantityReserved, Integer reorderLevel, BigDecimal unitCost, boolean lowStock) {}
    public record InventoryMovementDto(Long id, String partNumber, StockMovementType movementType, Integer quantityDelta, Integer balanceAfter, String referenceCode, String performedBy, String notes, LocalDateTime createdAt) {}

    public record SupplierCreate(@NotBlank String supplierCode, @NotBlank String supplierName, @NotBlank String companyName, @NotBlank String contactPerson, @NotBlank @Email String email, @NotBlank String phone, String address, String supportingDocRef) {}
    public record SupplierDto(Long id, String supplierCode, String supplierName, String companyName, String contactPerson, String email, String phone, String address, String status, String supportingDocRef) {}
    public record PrLineInput(@NotNull Long sparePartId, @NotNull @Min(1) Integer quantity) {}
    public record PurchaseRequestCreate(@NotNull Long organizationId, String notes, @NotEmpty List<PrLineInput> items) {}
    public record PurchaseRequestDto(Long id, String prNumber, Long organizationId, String requestedBy, String approvedBy, PurchaseRequestStatus status, String notes, LocalDateTime createdAt) {}
    public record PurchaseOrderCreate(Long purchaseRequestId, @NotNull Long supplierId, @NotNull Long organizationId, @NotEmpty List<PrLineInput> items) {}
    public record PurchaseOrderItemDto(Long id, Long sparePartId, String partNumber, String partName, Integer orderedQty, Integer receivedQty, BigDecimal unitPrice) {}
    public record PurchaseOrderDto(Long id, String poNumber, Long supplierId, String supplierName, Long organizationId, PurchaseOrderStatus status, BigDecimal totalAmount, String approvedBy, List<PurchaseOrderItemDto> items, LocalDateTime createdAt) {}
    public record GrnLineInput(@NotNull Long sparePartId, @NotNull @Min(1) Integer receivedQty) {}
    public record GrnRequest(@NotEmpty List<GrnLineInput> items, String discrepancyNotes) {}
    public record GoodsReceiptDto(Long id, String grnNumber, String poNumber, String receivedBy, Integer receivedQtyTotal, String discrepancyNotes, LocalDateTime receivedAt) {}

    public record DocumentCreate(@NotBlank String title, @NotNull DocumentCategory category, @NotNull Long organizationId, @NotBlank String associatedEntityType, @NotNull Long associatedEntityId, LocalDate expiryDate, @NotBlank String fileName) {}
    public record DocumentDto(Long id, String documentCode, String title, DocumentCategory category, Long organizationId, String associatedEntityType, Long associatedEntityId, LocalDate expiryDate, DocumentStatus status, String uploadedBy, String approvedBy) {}

    public record ExpenseCreate(@NotNull Long organizationId, Long aircraftId, Long workOrderId, @NotNull ExpenseCategory category, @NotNull @DecimalMin("0.01") BigDecimal amount, @NotNull LocalDate expenseDate, String description) {}
    public record ExpenseDto(Long id, String expenseCode, Long organizationId, Long aircraftId, Long workOrderId, ExpenseCategory category, BigDecimal amount, LocalDate expenseDate, String status, String description) {}
    public record InvoiceDto(Long id, String invoiceNumber, String supplierName, Long organizationId, BigDecimal amount, LocalDate invoiceDate, InvoiceStatus status) {}

    public record AvailabilityUpdateRequest(@NotNull AircraftAvailabilityStatus status, @NotBlank String externalApprovalRef) {}
    public record AvailabilityHistoryDto(Long id, Long aircraftId, String aircraftReg, String previousStatus, String newStatus, String externalApprovalRef, String changedBy, LocalDateTime changedAt) {}

    public record QualityAuditCreate(@NotNull Long organizationId, @NotBlank String auditTitle, @NotNull LocalDate scheduledDate, @NotBlank String leadAuditor, String regulatoryRef) {}
    public record QualityAuditDto(Long id, String auditCode, Long organizationId, String auditTitle, LocalDate scheduledDate, String leadAuditor, String regulatoryRef, String status, String findingsSummary) {}
    public record NotificationDto(Long id, Long organizationId, String targetRole, String title, String message, String category, Boolean isRead, LocalDateTime createdAt) {}
    public record AuditLogDto(Long id, Long actorUserId, String actorUsername, String action, String entityType, String entityId, String previousValue, String updatedValue, String ipAddress, LocalDateTime createdAt) {}
}

package com.aeromaintain.controller;

import com.aeromaintain.dto.AeroDtos.*;
import com.aeromaintain.enums.*;
import com.aeromaintain.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class SupplyComplianceController {
    private final InspectionWorkforceInventoryService opsService;
    private final ComplianceReportsService complianceService;

    // Inspections & Quality
    @GetMapping("/inspections")
    public ApiResponse<List<InspectionDto>> listInspections(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(opsService.listInspections(orgId));
    }

    @PostMapping("/inspections")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MAINTENANCE_MANAGER','QUALITY_MANAGER')")
    public ResponseEntity<ApiResponse<InspectionDto>> createInspection(@Valid @RequestBody InspectionCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Inspection scheduled", opsService.createInspection(req)));
    }

    @PatchMapping("/inspections/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','QUALITY_MANAGER','MAINTENANCE_MANAGER')")
    public ApiResponse<InspectionDto> updateInspection(@PathVariable Long id, @RequestParam InspectionStatus status) {
        return ApiResponse.ok("Inspection updated", opsService.updateInspectionStatus(id, status));
    }

    @PostMapping("/inspections/{id}/findings")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','QUALITY_MANAGER','MAINTENANCE_MANAGER','AIRCRAFT_ENGINEER')")
    public ResponseEntity<ApiResponse<Void>> addFinding(@PathVariable Long id, @Valid @RequestBody InspectionFindingCreate req) {
        opsService.addInspectionFinding(id, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Inspection finding logged", null));
    }

    @GetMapping("/quality/audits")
    public ApiResponse<List<QualityAuditDto>> listAudits(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(complianceService.listQualityAudits(orgId));
    }

    @PostMapping("/quality/audits")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','QUALITY_MANAGER')")
    public ResponseEntity<ApiResponse<QualityAuditDto>> createAudit(@Valid @RequestBody QualityAuditCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Quality audit scheduled", complianceService.createQualityAudit(req)));
    }

    @GetMapping("/quality/corrective-actions")
    public ApiResponse<List<CorrectiveActionDto>> listCorrectiveActions(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(opsService.listCorrectiveActions(orgId));
    }

    @PostMapping("/quality/corrective-actions")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','QUALITY_MANAGER','MAINTENANCE_MANAGER')")
    public ResponseEntity<ApiResponse<CorrectiveActionDto>> createCorrectiveAction(@Valid @RequestBody CorrectiveActionCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Corrective action created", opsService.createCorrectiveAction(req)));
    }

    // Employees & Qualifications
    @GetMapping("/employees")
    public ApiResponse<Page<EmployeeDto>> listEmployees(
            @RequestParam(required = false) Long orgId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "35") int size) {
        return ApiResponse.ok(opsService.listEmployees(orgId, PageRequest.of(page, size)));
    }

    @PostMapping("/employees")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MAINTENANCE_MANAGER')")
    public ResponseEntity<ApiResponse<EmployeeDto>> createEmployee(@Valid @RequestBody EmployeeCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Technician registered", opsService.createEmployee(req)));
    }

    @GetMapping("/employees/qualifications")
    public ApiResponse<List<QualificationDto>> listQualifications() {
        return ApiResponse.ok(opsService.listQualifications());
    }

    @GetMapping("/employees/departments")
    public ApiResponse<List<DepartmentDto>> listDepartments(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(opsService.listDepartments(orgId));
    }

    // Spare Parts & Inventory
    @GetMapping("/spare-parts")
    public ApiResponse<List<SparePartDto>> listParts() {
        return ApiResponse.ok(opsService.listSpareParts());
    }

    @PostMapping("/spare-parts")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<SparePartDto>> createPart(@Valid @RequestBody SparePartCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Spare part cataloged", opsService.createSparePart(req)));
    }

    @GetMapping("/inventory")
    public ApiResponse<List<InventoryDto>> listInventory(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(opsService.listInventory(orgId));
    }

    @PostMapping("/inventory/adjust")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER','MAINTENANCE_MANAGER')")
    public ApiResponse<InventoryDto> adjustStock(@Valid @RequestBody StockAdjustRequest req) {
        return ApiResponse.ok("Inventory updated atomically", opsService.adjustStock(req));
    }

    @GetMapping("/inventory/movements")
    public ApiResponse<List<InventoryMovementDto>> listMovements() {
        return ApiResponse.ok(opsService.listMovements());
    }

    // Suppliers & Procurement
    @GetMapping("/suppliers")
    public ApiResponse<List<SupplierDto>> listSuppliers() {
        return ApiResponse.ok(opsService.listSuppliers());
    }

    @PostMapping("/suppliers")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<SupplierDto>> createSupplier(@Valid @RequestBody SupplierCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Supplier registered", opsService.createSupplier(req)));
    }

    @GetMapping("/procurement/requests")
    public ApiResponse<List<PurchaseRequestDto>> listPrs(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(opsService.listPurchaseRequests(orgId));
    }

    @PostMapping("/procurement/requests")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER','PROCUREMENT_MANAGER','MAINTENANCE_MANAGER')")
    public ResponseEntity<ApiResponse<PurchaseRequestDto>> createPr(@Valid @RequestBody PurchaseRequestCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("PR submitted", opsService.createPurchaseRequest(req)));
    }

    @PatchMapping("/procurement/requests/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','MAINTENANCE_MANAGER','FINANCE_MANAGER')")
    public ApiResponse<PurchaseRequestDto> updatePrStatus(@PathVariable Long id, @RequestParam PurchaseRequestStatus status) {
        return ApiResponse.ok("PR status updated", opsService.updatePrStatus(id, status));
    }

    @GetMapping("/procurement/orders")
    public ApiResponse<List<PurchaseOrderDto>> listPos(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(opsService.listPurchaseOrders(orgId));
    }

    @PostMapping("/procurement/orders")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<PurchaseOrderDto>> createPo(@Valid @RequestBody PurchaseOrderCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("PO generated", opsService.createPurchaseOrder(req)));
    }

    @PatchMapping("/procurement/orders/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PROCUREMENT_MANAGER','FINANCE_MANAGER','MAINTENANCE_MANAGER')")
    public ApiResponse<PurchaseOrderDto> updatePoStatus(@PathVariable Long id, @RequestParam PurchaseOrderStatus status) {
        return ApiResponse.ok("PO status updated", opsService.updatePoStatus(id, status));
    }

    @PostMapping("/procurement/orders/{id}/receive")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','INVENTORY_MANAGER','PROCUREMENT_MANAGER')")
    public ResponseEntity<ApiResponse<GoodsReceiptDto>> receiveGoods(@PathVariable Long id, @Valid @RequestBody GrnRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Goods receipt processed", opsService.receiveGoods(id, req)));
    }

    // Documents, Finance, Notifications, Reports & Audit Logs
    @GetMapping("/documents")
    public ApiResponse<List<DocumentDto>> listDocuments(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(complianceService.listDocuments(orgId));
    }

    @PostMapping("/documents")
    public ResponseEntity<ApiResponse<DocumentDto>> uploadDocument(@Valid @RequestBody DocumentCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Document registered", complianceService.uploadDocument(req)));
    }

    @PatchMapping("/documents/{id}/approve")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','QUALITY_MANAGER','MAINTENANCE_MANAGER')")
    public ApiResponse<DocumentDto> approveDocument(@PathVariable Long id, @RequestParam DocumentStatus status) {
        return ApiResponse.ok("Document reviewed", complianceService.approveDocument(id, status));
    }

    @GetMapping("/expenses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER','MAINTENANCE_MANAGER','AUDITOR')")
    public ApiResponse<List<ExpenseDto>> listExpenses(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(complianceService.listExpenses(orgId));
    }

    @PostMapping("/expenses")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER','MAINTENANCE_MANAGER')")
    public ResponseEntity<ApiResponse<ExpenseDto>> createExpense(@Valid @RequestBody ExpenseCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Expense recorded", complianceService.createExpense(req)));
    }

    @GetMapping("/expenses/invoices")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER','PROCUREMENT_MANAGER','AUDITOR')")
    public ApiResponse<List<InvoiceDto>> listInvoices(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(complianceService.listInvoices(orgId));
    }

    @PatchMapping("/expenses/invoices/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','FINANCE_MANAGER')")
    public ApiResponse<InvoiceDto> updateInvoiceStatus(@PathVariable Long id, @RequestParam InvoiceStatus status) {
        return ApiResponse.ok("Invoice updated", complianceService.updateInvoiceStatus(id, status));
    }

    @GetMapping("/notifications")
    public ApiResponse<List<NotificationDto>> listNotifications(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(complianceService.listNotifications(orgId));
    }

    @PatchMapping("/notifications/{id}/read")
    public ApiResponse<NotificationDto> markRead(@PathVariable Long id) {
        return ApiResponse.ok(complianceService.markNotificationRead(id));
    }

    @GetMapping("/reports/dashboard")
    public ApiResponse<Map<String, Object>> dashboard(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(complianceService.buildDashboard(orgId));
    }

    @GetMapping("/reports/work-orders/csv")
    public ResponseEntity<String> exportWorkOrdersCsv(@RequestParam(required = false) Long orgId) {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=aeromaintain-work-orders.csv")
            .contentType(MediaType.parseMediaType("text/csv"))
            .body(complianceService.exportWorkOrdersCsv(orgId));
    }

    @GetMapping("/audit-logs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','AUDITOR','QUALITY_MANAGER','MAINTENANCE_MANAGER')")
    public ApiResponse<List<AuditLogDto>> listAuditLogs() {
        return ApiResponse.ok(complianceService.listAuditLogs());
    }
}

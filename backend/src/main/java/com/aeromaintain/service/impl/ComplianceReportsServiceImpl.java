package com.aeromaintain.service.impl;

import com.aeromaintain.dto.AeroDtos.*;
import com.aeromaintain.entity.ComplianceFinanceAuditEntities.*;
import com.aeromaintain.entity.FleetMaintenanceEntities.*;
import com.aeromaintain.entity.IdentityOrgEntities.OrganizationEntity;
import com.aeromaintain.entity.SupplyProcurementEntities.*;
import com.aeromaintain.entity.WorkforceInspectionEntities.EmployeeEntity;
import com.aeromaintain.entity.WorkforceInspectionEntities.InspectionEntity;
import com.aeromaintain.enums.*;
import com.aeromaintain.exception.AeroExceptions.*;
import com.aeromaintain.mapper.AeroMapper;
import com.aeromaintain.repository.AeroRepositories.*;
import com.aeromaintain.service.ComplianceReportsService;
import com.aeromaintain.util.AuditHelper;
import com.aeromaintain.validation.AeroValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ComplianceReportsServiceImpl implements ComplianceReportsService {
    private final DocumentRepo docRepo;
    private final DocumentVersionRepo docVerRepo;
    private final ExpenseRepo expenseRepo;
    private final InvoiceRepo invoiceRepo;
    private final QualityAuditRepo auditRepo;
    private final NotificationRepo notifRepo;
    private final AuditLogRepo auditLogRepo;
    private final OrganizationRepo orgRepo;
    private final AircraftRepo aircraftRepo;
    private final MaintenanceScheduleRepo scheduleRepo;
    private final WorkOrderRepo workOrderRepo;
    private final InspectionRepo inspectionRepo;
    private final InventoryRepo invRepo;
    private final PurchaseRequestRepo prRepo;
    private final EmployeeRepo empRepo;
    private final QualificationRepo qualRepo;
    private final AuditHelper auditHelper;
    private final AeroValidators validators;

    @Override
    @Transactional(readOnly = true)
    public List<DocumentDto> listDocuments(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<MaintenanceDocumentEntity> list = eff != null ? docRepo.findByOrganizationId(eff) : docRepo.findAll();
        return list.stream().map(AeroMapper::toDocumentDto).toList();
    }

    @Override
    public DocumentDto uploadDocument(DocumentCreate req) {
        validators.enforceOrganizationAccess(req.organizationId());
        OrganizationEntity org = orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Org not found"));
        MaintenanceDocumentEntity saved = docRepo.save(MaintenanceDocumentEntity.builder()
            .documentCode("DOC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .title(req.title()).category(req.category()).organization(org)
            .associatedEntityType(req.associatedEntityType()).associatedEntityId(req.associatedEntityId())
            .expiryDate(req.expiryDate()).status(DocumentStatus.PENDING_REVIEW)
            .uploadedBy(validators.currentUsername()).build());
        docVerRepo.save(DocumentVersionEntity.builder()
            .document(saved).versionNumber(1).fileName(req.fileName()).uploadedBy(validators.currentUsername()).build());
        auditHelper.record("UPLOAD_DOCUMENT", "DOCUMENT", saved.getId().toString(), null, saved.getDocumentCode());
        return AeroMapper.toDocumentDto(saved);
    }

    @Override
    public DocumentDto approveDocument(Long id, DocumentStatus status) {
        MaintenanceDocumentEntity doc = docRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Document not found"));
        validators.enforceOrganizationAccess(doc.getOrganization().getId());
        if (doc.getStatus() == DocumentStatus.APPROVED) {
            throw new ConflictException("Historical approved documents cannot be silently modified");
        }
        String prev = doc.getStatus().name();
        doc.setStatus(status);
        doc.setApprovedBy(validators.currentUsername());
        MaintenanceDocumentEntity saved = docRepo.save(doc);
        auditHelper.record("APPROVE_DOCUMENT", "DOCUMENT", id.toString(), prev, status.name());
        return AeroMapper.toDocumentDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseDto> listExpenses(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<MaintenanceExpenseEntity> list = eff != null ? expenseRepo.findByOrganizationId(eff) : expenseRepo.findAll();
        return list.stream().map(AeroMapper::toExpenseDto).toList();
    }

    @Override
    public ExpenseDto createExpense(ExpenseCreate req) {
        validators.enforceOrganizationAccess(req.organizationId());
        OrganizationEntity org = orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Org not found"));
        MaintenanceExpenseEntity saved = expenseRepo.save(MaintenanceExpenseEntity.builder()
            .expenseCode("EXP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .organization(org).aircraftId(req.aircraftId()).workOrderId(req.workOrderId())
            .category(req.category()).amount(req.amount()).expenseDate(req.expenseDate())
            .status("SUBMITTED").description(req.description()).build());
        auditHelper.record("CREATE_EXPENSE", "EXPENSE", saved.getId().toString(), null, "$" + req.amount());
        return AeroMapper.toExpenseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InvoiceDto> listInvoices(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<InvoiceEntity> list = eff != null ? invoiceRepo.findByOrganizationId(eff) : invoiceRepo.findAll();
        return list.stream().map(i -> new InvoiceDto(i.getId(), i.getInvoiceNumber(), i.getSupplier().getCompanyName(), i.getOrganization().getId(), i.getAmount(), i.getInvoiceDate(), i.getStatus())).toList();
    }

    @Override
    public InvoiceDto updateInvoiceStatus(Long id, InvoiceStatus status) {
        InvoiceEntity inv = invoiceRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Invoice not found"));
        validators.enforceOrganizationAccess(inv.getOrganization().getId());
        String prev = inv.getStatus().name();
        inv.setStatus(status);
        InvoiceEntity saved = invoiceRepo.save(inv);
        auditHelper.record("UPDATE_INVOICE", "INVOICE", id.toString(), prev, status.name());
        return new InvoiceDto(saved.getId(), saved.getInvoiceNumber(), saved.getSupplier().getCompanyName(), saved.getOrganization().getId(), saved.getAmount(), saved.getInvoiceDate(), saved.getStatus());
    }

    @Override
    @Transactional(readOnly = true)
    public List<QualityAuditDto> listQualityAudits(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<QualityAuditEntity> list = eff != null ? auditRepo.findByOrganizationId(eff) : auditRepo.findAll();
        return list.stream().map(a -> new QualityAuditDto(a.getId(), a.getAuditCode(), a.getOrganization().getId(), a.getAuditTitle(), a.getScheduledDate(), a.getLeadAuditor(), a.getRegulatoryRef(), a.getStatus(), a.getFindingsSummary())).toList();
    }

    @Override
    public QualityAuditDto createQualityAudit(QualityAuditCreate req) {
        validators.enforceOrganizationAccess(req.organizationId());
        OrganizationEntity org = orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Org not found"));
        QualityAuditEntity a = auditRepo.save(QualityAuditEntity.builder()
            .auditCode("QA-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .organization(org).auditTitle(req.auditTitle()).scheduledDate(req.scheduledDate())
            .leadAuditor(req.leadAuditor()).regulatoryRef(req.regulatoryRef()).build());
        auditHelper.record("CREATE_QUALITY_AUDIT", "QUALITY_AUDIT", a.getId().toString(), null, a.getAuditCode());
        return new QualityAuditDto(a.getId(), a.getAuditCode(), a.getOrganization().getId(), a.getAuditTitle(), a.getScheduledDate(), a.getLeadAuditor(), a.getRegulatoryRef(), a.getStatus(), a.getFindingsSummary());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationDto> listNotifications(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<NotificationEntity> list = eff != null ? notifRepo.findByOrganizationIdOrderByCreatedAtDesc(eff) : notifRepo.findAll();
        return list.stream().map(n -> new NotificationDto(n.getId(), n.getOrganization().getId(), n.getTargetRole(), n.getTitle(), n.getMessage(), n.getCategory(), n.getIsRead(), n.getCreatedAt())).toList();
    }

    @Override
    public NotificationDto markNotificationRead(Long id) {
        NotificationEntity n = notifRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        n.setIsRead(true);
        NotificationEntity s = notifRepo.save(n);
        return new NotificationDto(s.getId(), s.getOrganization().getId(), s.getTargetRole(), s.getTitle(), s.getMessage(), s.getCategory(), s.getIsRead(), s.getCreatedAt());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLogDto> listAuditLogs() {
        return auditLogRepo.findTop150ByOrderByCreatedAtDesc().stream().map(AeroMapper::toAuditDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> buildDashboard(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<AircraftEntity> fleet = eff != null ? aircraftRepo.findByOrganizationId(eff) : aircraftRepo.findAll();
        List<MaintenanceScheduleEntity> schedules = eff != null ? scheduleRepo.findByAircraftOrganizationId(eff) : scheduleRepo.findAll();
        List<WorkOrderEntity> workOrders = eff != null ? workOrderRepo.findByAircraftOrganizationId(eff) : workOrderRepo.findAll();
        List<InspectionEntity> inspections = eff != null ? inspectionRepo.findByAircraftOrganizationId(eff) : inspectionRepo.findAll();
        List<InventoryEntity> inv = eff != null ? invRepo.findByOrganizationId(eff) : invRepo.findAll();
        List<PurchaseRequestEntity> prs = eff != null ? prRepo.findByOrganizationId(eff) : prRepo.findAll();
        List<EmployeeEntity> employees = empRepo.findAll().stream().filter(e -> eff == null || e.getOrganization().getId().equals(eff)).toList();
        List<MaintenanceExpenseEntity> expenses = eff != null ? expenseRepo.findByOrganizationId(eff) : expenseRepo.findAll();

        long lowStock = inv.stream().filter(i -> i.getQuantityAvailable() <= i.getSparePart().getReorderLevel()).count();
        int totalPartsQty = inv.stream().mapToInt(InventoryEntity::getQuantityAvailable).sum();
        BigDecimal totalSpend = expenses.stream().map(MaintenanceExpenseEntity::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> kpis = new LinkedHashMap<>();
        kpis.put("totalAircraft", fleet.size());
        kpis.put("activeAircraft", fleet.stream().filter(a -> a.getAvailabilityStatus() == AircraftAvailabilityStatus.AVAILABLE).count());
        kpis.put("aircraftUnderMaintenance", fleet.stream().filter(a -> a.getAvailabilityStatus() == AircraftAvailabilityStatus.UNDER_MAINTENANCE).count());
        kpis.put("scheduledEvents", schedules.size());
        kpis.put("openWorkOrders", workOrders.stream().filter(w -> w.getStatus() != WorkOrderStatus.CLOSED && w.getStatus() != WorkOrderStatus.CANCELLED).count());
        kpis.put("pendingInspections", inspections.stream().filter(i -> i.getStatus() != InspectionStatus.CLOSED).count());
        kpis.put("availableSpareParts", totalPartsQty);
        kpis.put("lowStockSpareParts", lowStock);
        kpis.put("pendingProcurementRequests", prs.stream().filter(p -> p.getStatus() == PurchaseRequestStatus.SUBMITTED).count());
        kpis.put("activeTechnicians", employees.size());
        kpis.put("expiredQualifications", qualRepo.findByExpiryDateBefore(java.time.LocalDate.now()).size());
        kpis.put("monthlyExpenditure", totalSpend);

        List<Map<String, Object>> woByStatus = workOrders.stream()
            .collect(Collectors.groupingBy(w -> w.getStatus().name(), Collectors.counting()))
            .entrySet().stream().map(e -> Map.<String, Object>of("status", e.getKey(), "count", e.getValue())).toList();

        List<Map<String, Object>> expByCat = expenses.stream()
            .collect(Collectors.groupingBy(e -> e.getCategory().name(), Collectors.reducing(BigDecimal.ZERO, MaintenanceExpenseEntity::getAmount, BigDecimal::add)))
            .entrySet().stream().map(e -> Map.<String, Object>of("category", e.getKey(), "amount", e.getValue())).toList();

        List<Map<String, Object>> availByStatus = fleet.stream()
            .collect(Collectors.groupingBy(a -> a.getAvailabilityStatus().name(), Collectors.counting()))
            .entrySet().stream().map(e -> Map.<String, Object>of("status", e.getKey(), "count", e.getValue())).toList();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("kpis", kpis);
        out.put("workOrdersByStatus", woByStatus);
        out.put("expensesByCategory", expByCat);
        out.put("aircraftAvailability", availByStatus);
        out.put("recentActivities", auditLogRepo.findTop150ByOrderByCreatedAtDesc().stream().limit(8).map(AeroMapper::toAuditDto).toList());
        return out;
    }

    @Override
    @Transactional(readOnly = true)
    public String exportWorkOrdersCsv(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<WorkOrderEntity> list = eff != null ? workOrderRepo.findByAircraftOrganizationId(eff) : workOrderRepo.findAll();
        StringBuilder sb = new StringBuilder("WO Number,Aircraft Reg,Category,Priority,Start Date,Planned End,Status\n");
        for (WorkOrderEntity w : list) {
            sb.append(w.getWorkOrderNumber()).append(",")
              .append(w.getAircraft().getRegistrationNumber()).append(",")
              .append(w.getCategory()).append(",")
              .append(w.getPriority()).append(",")
              .append(w.getPlannedStartDate()).append(",")
              .append(w.getPlannedCompletionDate()).append(",")
              .append(w.getStatus()).append("\n");
        }
        return sb.toString();
    }
}

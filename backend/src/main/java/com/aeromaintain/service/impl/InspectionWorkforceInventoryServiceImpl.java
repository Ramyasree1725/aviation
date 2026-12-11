package com.aeromaintain.service.impl;

import com.aeromaintain.dto.AeroDtos.*;
import com.aeromaintain.entity.ComplianceFinanceAuditEntities.*;
import com.aeromaintain.entity.FleetMaintenanceEntities.AircraftEntity;
import com.aeromaintain.entity.IdentityOrgEntities.*;
import com.aeromaintain.entity.SupplyProcurementEntities.*;
import com.aeromaintain.entity.WorkforceInspectionEntities.*;
import com.aeromaintain.enums.*;
import com.aeromaintain.exception.AeroExceptions.*;
import com.aeromaintain.mapper.AeroMapper;
import com.aeromaintain.repository.AeroRepositories.*;
import com.aeromaintain.service.InspectionWorkforceInventoryService;
import com.aeromaintain.util.AuditHelper;
import com.aeromaintain.validation.AeroValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class InspectionWorkforceInventoryServiceImpl implements InspectionWorkforceInventoryService {
    private final InspectionRepo inspRepo;
    private final InspectionFindingRepo findingRepo;
    private final CorrectiveActionRepo actionRepo;
    private final AircraftRepo aircraftRepo;
    private final EmployeeRepo empRepo;
    private final QualificationRepo qualRepo;
    private final DepartmentRepo deptRepo;
    private final OrganizationRepo orgRepo;
    private final SparePartCategoryRepo partCatRepo;
    private final SparePartRepo partRepo;
    private final SupplierRepo supplierRepo;
    private final InventoryRepo invRepo;
    private final InventoryMovementRepo moveRepo;
    private final PurchaseRequestRepo prRepo;
    private final PurchaseOrderRepo poRepo;
    private final GoodsReceiptRepo grnRepo;
    private final ExpenseRepo expenseRepo;
    private final NotificationRepo notifRepo;
    private final AuditHelper auditHelper;
    private final AeroValidators validators;

    @Override
    @Transactional(readOnly = true)
    public List<InspectionDto> listInspections(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<InspectionEntity> list = eff != null ? inspRepo.findByAircraftOrganizationId(eff) : inspRepo.findAll();
        return list.stream().map(AeroMapper::toInspectionDto).toList();
    }

    @Override
    public InspectionDto createInspection(InspectionCreate req) {
        AircraftEntity ac = aircraftRepo.findById(req.aircraftId()).orElseThrow(() -> new ResourceNotFoundException("Aircraft not found"));
        validators.enforceOrganizationAccess(ac.getOrganization().getId());
        InspectionEntity saved = inspRepo.save(InspectionEntity.builder()
            .inspectionRef("INSP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .aircraft(ac).category(req.category()).scheduledDate(req.scheduledDate())
            .assignedInspector(req.assignedInspector()).documentReference(req.documentReference())
            .status(InspectionStatus.SCHEDULED).build());
        auditHelper.record("CREATE_INSPECTION", "INSPECTION", saved.getId().toString(), null, saved.getInspectionRef());
        return AeroMapper.toInspectionDto(saved);
    }

    @Override
    public InspectionDto updateInspectionStatus(Long id, InspectionStatus status) {
        InspectionEntity ins = inspRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Inspection not found"));
        if (ins.getStatus() == InspectionStatus.CLOSED) {
            throw new ConflictException("Closed inspection records are immutable");
        }
        String prev = ins.getStatus().name();
        ins.setStatus(status);
        ins.setReviewedBy(validators.currentUsername());
        InspectionEntity saved = inspRepo.save(ins);
        auditHelper.record("UPDATE_INSPECTION", "INSPECTION", id.toString(), prev, status.name());
        return AeroMapper.toInspectionDto(saved);
    }

    @Override
    public void addInspectionFinding(Long inspectionId, InspectionFindingCreate req) {
        InspectionEntity ins = inspRepo.findById(inspectionId).orElseThrow(() -> new ResourceNotFoundException("Inspection not found"));
        findingRepo.save(InspectionFindingEntity.builder()
            .inspection(ins).findingSummary(req.findingSummary()).severity(req.severity())
            .recordedBy(validators.currentUsername()).build());
        ins.setStatus(InspectionStatus.FINDINGS_LOGGED);
        inspRepo.save(ins);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorrectiveActionDto> listCorrectiveActions(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<CorrectiveActionEntity> list = eff != null ? actionRepo.findByOrganizationId(eff) : actionRepo.findAll();
        return list.stream().map(c -> new CorrectiveActionDto(c.getId(), c.getInspection() != null ? c.getInspection().getId() : null, c.getOrganization().getId(), c.getTitle(), c.getAssignedTo(), c.getDueDate(), c.getStatus(), c.getCompletionNotes())).toList();
    }

    @Override
    public CorrectiveActionDto createCorrectiveAction(CorrectiveActionCreate req) {
        OrganizationEntity org = orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        InspectionEntity ins = req.inspectionId() != null ? inspRepo.findById(req.inspectionId()).orElse(null) : null;
        CorrectiveActionEntity c = actionRepo.save(CorrectiveActionEntity.builder()
            .inspection(ins).organization(org).title(req.title()).assignedTo(req.assignedTo()).dueDate(req.dueDate()).status("OPEN").build());
        return new CorrectiveActionDto(c.getId(), c.getInspection() != null ? c.getInspection().getId() : null, c.getOrganization().getId(), c.getTitle(), c.getAssignedTo(), c.getDueDate(), c.getStatus(), c.getCompletionNotes());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeDto> listEmployees(Long orgId, Pageable pageable) {
        Long eff = validators.resolveOrganizationScope(orgId);
        Page<EmployeeEntity> page = eff != null ? empRepo.findByOrganizationId(eff, pageable) : empRepo.findAll(pageable);
        return page.map(AeroMapper::toEmployeeDto);
    }

    @Override
    public EmployeeDto createEmployee(EmployeeCreate req) {
        validators.enforceOrganizationAccess(req.organizationId());
        if (empRepo.existsByEmployeeCode(req.employeeCode())) {
            throw new ConflictException("Duplicate employee code: " + req.employeeCode());
        }
        DepartmentEntity dept = deptRepo.findById(req.departmentId()).orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        OrganizationEntity org = orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Org not found"));
        EmployeeEntity saved = empRepo.save(EmployeeEntity.builder()
            .employeeCode(req.employeeCode()).fullName(req.fullName()).email(req.email()).phone(req.phone())
            .department(dept).organization(org).designation(req.designation()).joiningDate(req.joiningDate()).build());
        auditHelper.record("CREATE_EMPLOYEE", "EMPLOYEE", saved.getId().toString(), null, saved.getEmployeeCode());
        return AeroMapper.toEmployeeDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QualificationDto> listQualifications() {
        return qualRepo.findAll().stream().map(AeroMapper::toQualificationDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentDto> listDepartments(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<DepartmentEntity> list = eff != null ? deptRepo.findByOrganizationId(eff) : deptRepo.findAll();
        return list.stream().map(d -> new DepartmentDto(d.getId(), d.getCode(), d.getName(), d.getOrganization().getId(), d.getHeadName())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SparePartDto> listSpareParts() {
        return partRepo.findAll().stream().map(AeroMapper::toSparePartDto).toList();
    }

    @Override
    public SparePartDto createSparePart(SparePartCreate req) {
        if (partRepo.existsByPartNumber(req.partNumber())) {
            throw new ConflictException("Duplicate part number: " + req.partNumber());
        }
        SparePartCategoryEntity cat = partCatRepo.findById(req.categoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        SupplierEntity sup = req.supplierId() != null ? supplierRepo.findById(req.supplierId()).orElse(null) : null;
        SparePartEntity saved = partRepo.save(SparePartEntity.builder()
            .partNumber(req.partNumber()).partName(req.partName()).manufacturer(req.manufacturer())
            .serialNumber(req.serialNumber()).category(cat).unitOfMeasure(req.unitOfMeasure())
            .unitCost(req.unitCost()).reorderLevel(req.reorderLevel()).storageLocation(req.storageLocation())
            .supplier(sup).documentationRef(req.documentationRef()).build());
        return AeroMapper.toSparePartDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryDto> listInventory(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<InventoryEntity> list = eff != null ? invRepo.findByOrganizationId(eff) : invRepo.findAll();
        return list.stream().map(AeroMapper::toInventoryDto).toList();
    }

    @Override
    public InventoryDto adjustStock(StockAdjustRequest req) {
        validators.enforceOrganizationAccess(req.organizationId());
        SparePartEntity part = partRepo.findById(req.sparePartId()).orElseThrow(() -> new ResourceNotFoundException("Spare part not found"));
        OrganizationEntity org = orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Organization not found"));

        InventoryEntity inv = invRepo.findBySparePartIdAndOrganizationId(part.getId(), org.getId())
            .orElseGet(() -> invRepo.save(InventoryEntity.builder().sparePart(part).organization(org).quantityAvailable(0).quantityReserved(0).build()));

        int prev = inv.getQuantityAvailable();
        int next = prev + req.quantityDelta();
        if (next < 0) {
            throw new BadRequestException("Spare part inventory cannot become negative for part " + part.getPartNumber());
        }
        if (req.movementType() == StockMovementType.RESERVATION) {
            inv.setQuantityReserved(inv.getQuantityReserved() + Math.abs(req.quantityDelta()));
        }
        inv.setQuantityAvailable(next);
        InventoryEntity saved = invRepo.save(inv);

        moveRepo.save(InventoryMovementEntity.builder()
            .inventory(saved).movementType(req.movementType()).quantityDelta(req.quantityDelta()).balanceAfter(next)
            .referenceCode(req.referenceCode() != null ? req.referenceCode() : "MANUAL")
            .performedBy(validators.currentUsername()).notes(req.notes()).build());

        if (next <= part.getReorderLevel()) {
            notifRepo.save(NotificationEntity.builder()
                .organization(org).targetRole("INVENTORY_MANAGER")
                .title("Low-Stock Alert: " + part.getPartNumber())
                .message("Available balance " + next + " fell at or below reorder threshold " + part.getReorderLevel())
                .category("INVENTORY").build());
        }
        auditHelper.record("STOCK_MOVEMENT", "INVENTORY", saved.getId().toString(), String.valueOf(prev), String.valueOf(next));
        return AeroMapper.toInventoryDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryMovementDto> listMovements() {
        return moveRepo.findTop100ByOrderByCreatedAtDesc().stream()
            .map(m -> new InventoryMovementDto(m.getId(), m.getInventory().getSparePart().getPartNumber(), m.getMovementType(), m.getQuantityDelta(), m.getBalanceAfter(), m.getReferenceCode(), m.getPerformedBy(), m.getNotes(), m.getCreatedAt())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierDto> listSuppliers() {
        return supplierRepo.findAll().stream().map(AeroMapper::toSupplierDto).toList();
    }

    @Override
    public SupplierDto createSupplier(SupplierCreate req) {
        if (supplierRepo.existsBySupplierCode(req.supplierCode())) {
            throw new ConflictException("Duplicate supplier code: " + req.supplierCode());
        }
        SupplierEntity saved = supplierRepo.save(SupplierEntity.builder()
            .supplierCode(req.supplierCode()).supplierName(req.supplierName()).companyName(req.companyName())
            .contactPerson(req.contactPerson()).email(req.email()).phone(req.phone())
            .address(req.address()).supportingDocRef(req.supportingDocRef()).build());
        return AeroMapper.toSupplierDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseRequestDto> listPurchaseRequests(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<PurchaseRequestEntity> list = eff != null ? prRepo.findByOrganizationId(eff) : prRepo.findAll();
        return list.stream().map(AeroMapper::toPrDto).toList();
    }

    @Override
    public PurchaseRequestDto createPurchaseRequest(PurchaseRequestCreate req) {
        validators.enforceOrganizationAccess(req.organizationId());
        OrganizationEntity org = orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Org not found"));
        PurchaseRequestEntity pr = PurchaseRequestEntity.builder()
            .prNumber("PR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .organization(org).requestedBy(validators.currentUsername()).notes(req.notes()).build();
        for (PrLineInput line : req.items()) {
            SparePartEntity sp = partRepo.findById(line.sparePartId()).orElseThrow(() -> new ResourceNotFoundException("Part not found"));
            pr.getItems().add(PurchaseRequestItemEntity.builder().purchaseRequest(pr).sparePart(sp).requestedQty(line.quantity()).build());
        }
        return AeroMapper.toPrDto(prRepo.save(pr));
    }

    @Override
    public PurchaseRequestDto updatePrStatus(Long id, PurchaseRequestStatus status) {
        PurchaseRequestEntity pr = prRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Purchase request not found"));
        pr.setStatus(status);
        pr.setApprovedBy(validators.currentUsername());
        auditHelper.record("UPDATE_PR_STATUS", "PURCHASE_REQUEST", id.toString(), null, status.name());
        return AeroMapper.toPrDto(prRepo.save(pr));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseOrderDto> listPurchaseOrders(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<PurchaseOrderEntity> list = eff != null ? poRepo.findByOrganizationId(eff) : poRepo.findAll();
        return list.stream().map(AeroMapper::toPoDto).toList();
    }

    @Override
    public PurchaseOrderDto createPurchaseOrder(PurchaseOrderCreate req) {
        validators.enforceOrganizationAccess(req.organizationId());
        SupplierEntity sup = supplierRepo.findById(req.supplierId()).orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        OrganizationEntity org = orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Org not found"));
        PurchaseRequestEntity linked = null;
        if (req.purchaseRequestId() != null) {
            linked = prRepo.findById(req.purchaseRequestId()).orElseThrow(() -> new ResourceNotFoundException("PR not found"));
            if (linked.getStatus() != PurchaseRequestStatus.APPROVED) {
                throw new BadRequestException("Purchase request must be APPROVED before generating a PO");
            }
        }
        PurchaseOrderEntity po = PurchaseOrderEntity.builder()
            .poNumber("PO-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .purchaseRequest(linked).supplier(sup).organization(org).totalAmount(BigDecimal.ZERO).build();
        BigDecimal total = BigDecimal.ZERO;
        for (PrLineInput line : req.items()) {
            SparePartEntity sp = partRepo.findById(line.sparePartId()).orElseThrow(() -> new ResourceNotFoundException("Part not found"));
            total = total.add(sp.getUnitCost().multiply(BigDecimal.valueOf(line.quantity())));
            po.getItems().add(PurchaseOrderItemEntity.builder()
                .purchaseOrder(po).sparePart(sp).orderedQty(line.quantity()).receivedQty(0).unitPrice(sp.getUnitCost()).build());
        }
        po.setTotalAmount(total);
        PurchaseOrderEntity saved = poRepo.save(po);
        auditHelper.record("CREATE_PO", "PURCHASE_ORDER", saved.getId().toString(), null, saved.getPoNumber());
        return AeroMapper.toPoDto(saved);
    }

    @Override
    public PurchaseOrderDto updatePoStatus(Long id, PurchaseOrderStatus status) {
        PurchaseOrderEntity po = poRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("PO not found"));
        po.setStatus(status);
        if (status == PurchaseOrderStatus.APPROVED || status == PurchaseOrderStatus.ORDERED) {
            po.setApprovedBy(validators.currentUsername());
        }
        auditHelper.record("UPDATE_PO_STATUS", "PURCHASE_ORDER", id.toString(), null, status.name());
        return AeroMapper.toPoDto(poRepo.save(po));
    }

    @Override
    public GoodsReceiptDto receiveGoods(Long poId, GrnRequest req) {
        PurchaseOrderEntity po = poRepo.findById(poId).orElseThrow(() -> new ResourceNotFoundException("PO not found"));
        if (po.getStatus() != PurchaseOrderStatus.APPROVED && po.getStatus() != PurchaseOrderStatus.ORDERED && po.getStatus() != PurchaseOrderStatus.PARTIALLY_RECEIVED) {
            throw new BadRequestException("PO must be APPROVED, ORDERED, or PARTIALLY_RECEIVED before GRN");
        }
        int totalReceivedNow = 0;
        BigDecimal value = BigDecimal.ZERO;
        for (GrnLineInput line : req.items()) {
            PurchaseOrderItemEntity item = po.getItems().stream()
                .filter(i -> i.getSparePart().getId().equals(line.sparePartId()))
                .findFirst().orElseThrow(() -> new ResourceNotFoundException("Part not in PO"));
            int rem = item.getOrderedQty() - item.getReceivedQty();
            if (line.receivedQty() > rem) {
                throw new BadRequestException("Received quantity exceeds remaining open quantity: " + rem);
            }
            item.setReceivedQty(item.getReceivedQty() + line.receivedQty());
            totalReceivedNow += line.receivedQty();
            value = value.add(item.getUnitPrice().multiply(BigDecimal.valueOf(line.receivedQty())));
            adjustStock(new StockAdjustRequest(item.getSparePart().getId(), po.getOrganization().getId(), StockMovementType.GOODS_RECEIPT, line.receivedQty(), po.getPoNumber(), "GRN Verification"));
        }
        boolean done = po.getItems().stream().allMatch(i -> i.getReceivedQty() >= i.getOrderedQty());
        po.setStatus(done ? PurchaseOrderStatus.RECEIVED : PurchaseOrderStatus.PARTIALLY_RECEIVED);
        poRepo.save(po);

        GoodsReceiptEntity grn = grnRepo.save(GoodsReceiptEntity.builder()
            .grnNumber("GRN-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .purchaseOrder(po).receivedBy(validators.currentUsername())
            .receivedQtyTotal(totalReceivedNow).discrepancyNotes(req.discrepancyNotes()).build());

        if (value.compareTo(BigDecimal.ZERO) > 0) {
            expenseRepo.save(MaintenanceExpenseEntity.builder()
                .expenseCode("EXP-PO-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .organization(po.getOrganization()).category(ExpenseCategory.SPARE_PARTS)
                .amount(value).expenseDate(LocalDate.now()).status("APPROVED")
                .description("Spare parts GRN " + grn.getGrnNumber() + " for " + po.getPoNumber()).build());
        }
        auditHelper.record("GOODS_RECEIPT", "PURCHASE_ORDER", poId.toString(), null, grn.getGrnNumber());
        return new GoodsReceiptDto(grn.getId(), grn.getGrnNumber(), po.getPoNumber(), grn.getReceivedBy(), grn.getReceivedQtyTotal(), grn.getDiscrepancyNotes(), grn.getReceivedAt());
    }
}

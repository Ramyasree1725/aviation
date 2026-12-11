package com.aeromaintain.config;

import com.aeromaintain.entity.ComplianceFinanceAuditEntities.*;
import com.aeromaintain.entity.FleetMaintenanceEntities.*;
import com.aeromaintain.entity.IdentityOrgEntities.*;
import com.aeromaintain.entity.SupplyProcurementEntities.*;
import com.aeromaintain.entity.WorkforceInspectionEntities.*;
import com.aeromaintain.enums.*;
import com.aeromaintain.repository.AeroRepositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Component
@RequiredArgsConstructor
public class AeroMaintainDataSeeder implements CommandLineRunner {
    private final RoleRepo roleRepo;
    private final OrganizationRepo orgRepo;
    private final UserRepo userRepo;
    private final DepartmentRepo deptRepo;
    private final AircraftModelRepo modelRepo;
    private final AircraftRepo aircraftRepo;
    private final AircraftComponentRepo componentRepo;
    private final ComponentHistoryRepo compHistoryRepo;
    private final MaintenanceScheduleRepo scheduleRepo;
    private final MaintenanceRequestRepo maintReqRepo;
    private final WorkOrderRepo woRepo;
    private final InspectionRepo inspRepo;
    private final EmployeeRepo empRepo;
    private final QualificationRepo qualRepo;
    private final SparePartCategoryRepo partCatRepo;
    private final SupplierRepo supplierRepo;
    private final SparePartRepo partRepo;
    private final InventoryRepo invRepo;
    private final InventoryMovementRepo moveRepo;
    private final PurchaseRequestRepo prRepo;
    private final PurchaseOrderRepo poRepo;
    private final GoodsReceiptRepo grnRepo;
    private final DocumentRepo docRepo;
    private final ExpenseRepo expRepo;
    private final InvoiceRepo invcRepo;
    private final QualityAuditRepo auditRepo;
    private final NotificationRepo notifRepo;
    private final AuditLogRepo auditLogRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (roleRepo.count() > 0) return;

        Map<RoleType, RoleEntity> roles = new EnumMap<>(RoleType.class);
        for (RoleType rt : RoleType.values()) {
            roles.put(rt, roleRepo.save(RoleEntity.builder().name(rt).description("AeroMaintain " + rt.name()).build()));
        }

        // 2 Aviation Organizations & 3 Facilities reflected across fleet assignments
        OrganizationEntity org1 = orgRepo.save(OrganizationEntity.builder().code("ORG-SKY").name("SkyLine Regional Aviation").facilityLocation("Hangar Complex Alpha & Beta (BLR/DEL)").regulatoryReference("DGCA-CAR-145-01").build());
        OrganizationEntity org2 = orgRepo.save(OrganizationEntity.builder().code("ORG-APX").name("Apex Cargo Express Fleet").facilityLocation("Freight Hub Hangar Gamma (HYD)").regulatoryReference("FAA-145-APX-09").build());

        String hash = passwordEncoder.encode("Aero@1234");
        createUser("Super Admin", "superadmin@aeromaintain.demo", hash, roles.get(RoleType.SUPER_ADMIN), null);
        createUser("Maintenance Manager", "manager@aeromaintain.demo", hash, roles.get(RoleType.MAINTENANCE_MANAGER), org1);
        createUser("Aircraft Engineer", "engineer@aeromaintain.demo", hash, roles.get(RoleType.AIRCRAFT_ENGINEER), org1);
        createUser("Quality Manager", "quality@aeromaintain.demo", hash, roles.get(RoleType.QUALITY_MANAGER), org1);
        createUser("Inventory Manager", "inventory@aeromaintain.demo", hash, roles.get(RoleType.INVENTORY_MANAGER), org1);
        createUser("Procurement Manager", "procurement@aeromaintain.demo", hash, roles.get(RoleType.PROCUREMENT_MANAGER), org1);
        createUser("Lead Technician", "technician@aeromaintain.demo", hash, roles.get(RoleType.TECHNICIAN), org1);
        createUser("Finance Manager", "finance@aeromaintain.demo", hash, roles.get(RoleType.FINANCE_MANAGER), org1);
        createUser("Compliance Auditor", "auditor@aeromaintain.demo", hash, roles.get(RoleType.AUDITOR), null);

        List<DepartmentEntity> depts = List.of(
            deptRepo.save(DepartmentEntity.builder().code("DPT-LINE").name("Line Maintenance").organization(org1).headName("R. Kulkarni").build()),
            deptRepo.save(DepartmentEntity.builder().code("DPT-BASE").name("Base Airframe Hangar").organization(org1).headName("M. Subramanian").build()),
            deptRepo.save(DepartmentEntity.builder().code("DPT-AVIO").name("Avionics Engineering").organization(org1).headName("S. Deshmukh").build()),
            deptRepo.save(DepartmentEntity.builder().code("DPT-CARG").name("Cargo Fleet Ops").organization(org2).headName("K. Menon").build())
        );

        // 10 Aircraft Models
        String[][] modData = {
            {"B738", "Boeing", "737-800NG", "Narrow-Body Jet"},
            {"A320N", "Airbus", "A320neo", "Narrow-Body Jet"},
            {"E195E2", "Embraer", "E195-E2", "Regional Jet"},
            {"ATR72", "ATR", "ATR 72-600", "Turboprop"},
            {"B789", "Boeing", "787-9 Dreamliner", "Wide-Body Jet"},
            {"CRJ9", "Bombardier", "CRJ-900", "Regional Jet"},
            {"C56X", "Cessna", "Citation XLS+", "Business Jet"},
            {"A359", "Airbus", "A350-900", "Wide-Body Jet"},
            {"B763F", "Boeing", "767-300F", "Freighter"},
            {"B350", "Beechcraft", "King Air 350i", "Twin Turboprop"}
        };
        List<AircraftModelEntity> models = Arrays.stream(modData)
            .map(m -> modelRepo.save(AircraftModelEntity.builder().modelCode(m[0]).manufacturer(m[1]).modelName(m[2]).category(m[3]).build()))
            .toList();

        // 20 Aircraft Records (14 under Org 1, 6 under Org 2)
        String[] facilities = {"BLR Hangar Alpha", "DEL Hangar Beta", "HYD Cargo Hangar Gamma"};
        List<AircraftEntity> fleet = new ArrayList<>();
        for (int i = 1; i <= 20; i++) {
            OrganizationEntity org = i <= 14 ? org1 : org2;
            AircraftAvailabilityStatus st = i % 6 == 0 ? AircraftAvailabilityStatus.UNDER_MAINTENANCE
                : (i % 5 == 0 ? AircraftAvailabilityStatus.SCHEDULED_FOR_MAINTENANCE : AircraftAvailabilityStatus.AVAILABLE);
            fleet.add(aircraftRepo.save(AircraftEntity.builder()
                .registrationNumber(String.format("%s-%03d", i <= 14 ? "VT-SKY" : "VT-APX", i))
                .organization(org)
                .model(models.get((i - 1) % models.size()))
                .serialNumber(String.format("MSN-%05d", 42000 + i))
                .operatorName(org.getName())
                .manufacturingDate(LocalDate.of(2016 + (i % 7), 3, 12))
                .registrationDate(LocalDate.of(2017 + (i % 7), 6, 1))
                .availabilityStatus(st)
                .assignedFacility(facilities[(i - 1) % facilities.length])
                .build()));
        }

        // 50 Component Records
        String[] compCats = {"Avionics Transponder", "Hydraulic Actuator", "Landing Gear Assembly", "APU Turbine Unit", "Brake Control Valve"};
        for (int i = 1; i <= 50; i++) {
            AircraftEntity ac = fleet.get((i - 1) % fleet.size());
            AircraftComponentEntity comp = componentRepo.save(AircraftComponentEntity.builder()
                .partNumber(String.format("CMP-PN-%04d", i))
                .serialNumber(String.format("CMP-SN-%05d", 80000 + i))
                .componentCategory(compCats[(i - 1) % compCats.length])
                .manufacturer(i % 2 == 0 ? "Honeywell Aerospace" : "Collins Aerospace")
                .aircraft(ac)
                .installRecordRef(String.format("INST-REF-%03d", i))
                .documentReference(String.format("FORM1-DOC-%03d", i))
                .adminStatus("INSTALLED").build());
            compHistoryRepo.save(ComponentHistoryEntity.builder()
                .component(comp).aircraftId(ac.getId()).eventType("INSTALLED")
                .referenceCode(comp.getInstallRecordRef()).recordedBy("engineer@aeromaintain.demo")
                .notes("Baseline administrative component record").build());
        }

        // 30 Maintenance Schedules
        for (int i = 1; i <= 30; i++) {
            scheduleRepo.save(MaintenanceScheduleEntity.builder()
                .scheduleCode(String.format("SCH-2026-%03d", i))
                .aircraft(fleet.get((i - 1) % fleet.size()))
                .plannedDate(LocalDate.now().plusDays(i - 3))
                .taskReference("MPD-ADMIN-TASK-" + String.format("%03d", i))
                .approvedDocReference("AMM-REV24-SEC-" + (10 + i))
                .priority(i % 4 == 0 ? PriorityLevel.HIGH : PriorityLevel.MEDIUM)
                .status(i <= 5 ? "COMPLETED" : "SCHEDULED").build());
        }

        // 40 Work Orders & Maintenance Requests
        for (int i = 1; i <= 40; i++) {
            AircraftEntity ac = fleet.get((i - 1) % fleet.size());
            MaintenanceRequestEntity mr = maintReqRepo.save(MaintenanceRequestEntity.builder()
                .requestNumber(String.format("MR-2026-%03d", i))
                .aircraft(ac).category(i % 3 == 0 ? "Avionics Review" : "Scheduled Check")
                .priority(i % 5 == 0 ? PriorityLevel.HIGH : PriorityLevel.MEDIUM)
                .description("Administrative tracking request for " + ac.getRegistrationNumber())
                .approvedDocRef("ORG-MPD-REF-" + i)
                .requestedBy("manager@aeromaintain.demo").status("CONVERTED_TO_WO").build());
            WorkOrderStatus ws = i <= 16 ? WorkOrderStatus.CLOSED : (i <= 28 ? WorkOrderStatus.IN_PROGRESS : WorkOrderStatus.APPROVED);
            woRepo.save(WorkOrderEntity.builder()
                .workOrderNumber(String.format("WO-2026-%03d", i))
                .aircraft(ac).request(mr)
                .category(mr.getCategory()).priority(mr.getPriority())
                .department(depts.get((i - 1) % 3))
                .plannedStartDate(LocalDate.now().minusDays(20 - (i % 15)))
                .plannedCompletionDate(LocalDate.now().plusDays(10 - (i % 7)))
                .actualCompletionDate(ws == WorkOrderStatus.CLOSED ? LocalDate.now().minusDays(1) : null)
                .description("Scheduled engineering administrative package #" + i)
                .supportingDocRef("DOC-WO-" + i)
                .status(ws)
                .approvedBy("manager@aeromaintain.demo").build());
        }

        // 20 Inspections
        for (int i = 1; i <= 20; i++) {
            inspRepo.save(InspectionEntity.builder()
                .inspectionRef(String.format("INSP-2026-%03d", i))
                .aircraft(fleet.get((i - 1) % fleet.size()))
                .category(i % 2 == 0 ? "Quality Audit Review" : "Cabin & Exterior Admin Check")
                .scheduledDate(LocalDate.now().minusDays(10 - (i % 10)))
                .assignedInspector("Quality Inspector " + ((i % 4) + 1))
                .status(i <= 10 ? InspectionStatus.CLOSED : InspectionStatus.PENDING_REVIEW)
                .documentReference("QA-INSP-FORM-" + i)
                .reviewedBy(i <= 10 ? "quality@aeromaintain.demo" : null).build());
        }

        // 30 Technicians + Qualifications (including expired trigger sample)
        for (int i = 1; i <= 30; i++) {
            OrganizationEntity org = i <= 22 ? org1 : org2;
            EmployeeEntity emp = empRepo.save(EmployeeEntity.builder()
                .employeeCode(String.format("TECH-%04d", i))
                .fullName("AeroMaintain Specialist " + i)
                .email("tech" + i + "@aeromaintain.demo")
                .phone(String.format("+91-98800-%05d", 30000 + i))
                .department(org.equals(org1) ? depts.get((i - 1) % 3) : depts.get(3))
                .organization(org)
                .designation(i % 4 == 0 ? "Licensed Aircraft Engineer" : "Aviation Technician")
                .joiningDate(LocalDate.now().minusMonths(12 + i)).build());
            qualRepo.save(EmployeeQualificationEntity.builder()
                .employee(emp)
                .qualificationName(i % 2 == 0 ? "B1.1 Turbine Rating" : "B2 Avionics Admin Record")
                .authorizationRef(String.format("AUTH-LIC-%04d", i))
                .expiryDate(i <= 3 ? LocalDate.now().minusDays(10) : LocalDate.now().plusMonths(14))
                .verifiedByAuthority(i > 3).build());
        }

        // 10 Suppliers & 100 Spare Parts + Inventory & Movements
        List<SupplierEntity> suppliers = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            suppliers.add(supplierRepo.save(SupplierEntity.builder()
                .supplierCode(String.format("ASUP-%03d", i))
                .supplierName("AeroParts Rep " + i)
                .companyName("SkySource Aviation Logistics " + i)
                .contactPerson("Contact " + i)
                .email("supply" + i + "@aeroparts.demo")
                .phone(String.format("+91-97100-%05d", 10000 + i))
                .address("Aerospace SEZ Park Block " + i)
                .status("APPROVED").supportingDocRef("SUP-CERT-" + i).build()));
        }
        String[] partCats = {"Airframe Hardware", "Avionics Modules", "Hydraulic Seals", "Cabin Consumables", "Landing Gear Spares"};
        List<SparePartCategoryEntity> spCats = Arrays.stream(partCats)
            .map(n -> partCatRepo.save(SparePartCategoryEntity.builder().name(n).build())).toList();
        List<SparePartEntity> parts = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            SparePartEntity sp = partRepo.save(SparePartEntity.builder()
                .partNumber(String.format("PN-AERO-%04d", i))
                .partName(partCats[(i - 1) % partCats.length] + " Assembly " + i)
                .manufacturer(i % 2 == 0 ? "Safran" : "Parker Aerospace")
                .serialNumber(i <= 20 ? String.format("SP-SER-%04d", i) : null)
                .category(spCats.get((i - 1) % spCats.size()))
                .unitOfMeasure(i % 3 == 0 ? "Sets" : "Each")
                .unitCost(BigDecimal.valueOf(120 + i * 14L))
                .reorderLevel(10)
                .storageLocation("BIN-" + (char) ('A' + (i % 5)) + "-" + (10 + i))
                .supplier(suppliers.get((i - 1) % suppliers.size()))
                .documentationRef("8130-TAG-" + i).build());
            parts.add(sp);
            OrganizationEntity org = i <= 75 ? org1 : org2;
            int qty = i % 15 == 0 ? 6 : 25 + (i % 30);
            InventoryEntity inv = invRepo.save(InventoryEntity.builder().sparePart(sp).organization(org).quantityAvailable(qty).quantityReserved(0).build());
            if (i <= 25) {
                moveRepo.save(InventoryMovementEntity.builder().inventory(inv).movementType(StockMovementType.GOODS_RECEIPT).quantityDelta(qty).balanceAfter(qty).referenceCode("INIT-STOCK").performedBy("inventory@aeromaintain.demo").notes("Seeded stores receipt").build());
            }
        }

        // 15 Purchase Orders
        for (int i = 1; i <= 15; i++) {
            OrganizationEntity org = i <= 11 ? org1 : org2;
            PurchaseRequestEntity pr = prRepo.save(PurchaseRequestEntity.builder()
                .prNumber(String.format("PR-AERO-%03d", i))
                .organization(org).requestedBy("inventory@aeromaintain.demo")
                .approvedBy(i <= 11 ? "procurement@aeromaintain.demo" : null)
                .status(i <= 11 ? PurchaseRequestStatus.APPROVED : PurchaseRequestStatus.SUBMITTED)
                .notes("Scheduled hangar spare stock replenishment #" + i).build());
            SparePartEntity sp = parts.get(i - 1);
            int q = 12 + i;
            PurchaseOrderStatus pos = i <= 6 ? PurchaseOrderStatus.RECEIVED : (i <= 11 ? PurchaseOrderStatus.ORDERED : PurchaseOrderStatus.SUBMITTED);
            PurchaseOrderEntity po = PurchaseOrderEntity.builder()
                .poNumber(String.format("PO-AERO-%03d", i)).purchaseRequest(pr)
                .supplier(suppliers.get((i - 1) % suppliers.size())).organization(org)
                .status(pos).totalAmount(sp.getUnitCost().multiply(BigDecimal.valueOf(q)))
                .approvedBy(pos == PurchaseOrderStatus.SUBMITTED ? null : "finance@aeromaintain.demo").build();
            po.getItems().add(PurchaseOrderItemEntity.builder().purchaseOrder(po).sparePart(sp).orderedQty(q).receivedQty(pos == PurchaseOrderStatus.RECEIVED ? q : 0).unitPrice(sp.getUnitCost()).build());
            PurchaseOrderEntity savedPo = poRepo.save(po);
            if (pos == PurchaseOrderStatus.RECEIVED) {
                grnRepo.save(GoodsReceiptEntity.builder().grnNumber(String.format("GRN-AERO-%03d", i)).purchaseOrder(savedPo).receivedBy("inventory@aeromaintain.demo").receivedQtyTotal(q).discrepancyNotes("All tags matched").build());
            }
        }

        // Documents, Expenses, Invoices, Quality Audits, Notifications & Audit Log
        docRepo.save(MaintenanceDocumentEntity.builder().documentCode("DOC-AMM-001").title("B737-800 Administrative MPD Cross-Reference").category(DocumentCategory.AIRCRAFT_RECORD).organization(org1).associatedEntityType("AIRCRAFT").associatedEntityId(fleet.get(0).getId()).expiryDate(LocalDate.now().plusMonths(10)).status(DocumentStatus.APPROVED).uploadedBy("engineer@aeromaintain.demo").approvedBy("quality@aeromaintain.demo").build());
        docRepo.save(MaintenanceDocumentEntity.builder().documentCode("DOC-QA-002").title("CAR-145 Internal Quality Surveillance Manual").category(DocumentCategory.QUALITY_DOC).organization(org1).associatedEntityType("ORGANIZATION").associatedEntityId(org1.getId()).expiryDate(LocalDate.now().plusMonths(6)).status(DocumentStatus.PENDING_REVIEW).uploadedBy("quality@aeromaintain.demo").build());

        expRepo.save(MaintenanceExpenseEntity.builder().expenseCode("EXP-AERO-001").organization(org1).aircraftId(fleet.get(0).getId()).category(ExpenseCategory.SPARE_PARTS).amount(BigDecimal.valueOf(42800.00)).expenseDate(LocalDate.now().minusDays(4)).status("APPROVED").description("Landing gear seal & sensor kits").build());
        expRepo.save(MaintenanceExpenseEntity.builder().expenseCode("EXP-AERO-002").organization(org1).aircraftId(fleet.get(1).getId()).category(ExpenseCategory.LABOR).amount(BigDecimal.valueOf(18450.00)).expenseDate(LocalDate.now().minusDays(2)).status("APPROVED").description("Base hangar shift hours").build());
        expRepo.save(MaintenanceExpenseEntity.builder().expenseCode("EXP-AERO-003").organization(org2).aircraftId(fleet.get(14).getId()).category(ExpenseCategory.WORK_ORDER).amount(BigDecimal.valueOf(29600.00)).expenseDate(LocalDate.now().minusDays(1)).status("SUBMITTED").description("Freighter cargo door inspection admin package").build());

        invcRepo.save(InvoiceEntity.builder().invoiceNumber("AINV-2026-01").supplier(suppliers.get(0)).organization(org1).amount(BigDecimal.valueOf(42800.00)).invoiceDate(LocalDate.now().minusDays(5)).status(InvoiceStatus.PAID).build());
        invcRepo.save(InvoiceEntity.builder().invoiceNumber("AINV-2026-02").supplier(suppliers.get(1)).organization(org1).amount(BigDecimal.valueOf(19200.00)).invoiceDate(LocalDate.now().minusDays(1)).status(InvoiceStatus.PENDING).build());

        auditRepo.save(QualityAuditEntity.builder().auditCode("QA-2026-01").organization(org1).auditTitle("Q4 Stores Traceability & 8130 Documentation Review").scheduledDate(LocalDate.now().plusDays(7)).leadAuditor("quality@aeromaintain.demo").regulatoryRef("CAR-145.A.65").status("SCHEDULED").build());
        notifRepo.save(NotificationEntity.builder().organization(org1).targetRole("QUALITY_MANAGER").title("Expired Technician Qualifications Alert").message("3 technician qualification records have passed their recorded expiry date and require external renewal verification.").category("QUALIFICATION_EXPIRY").build());
        notifRepo.save(NotificationEntity.builder().organization(org1).targetRole("INVENTORY_MANAGER").title("Low-Stock Threshold Reached").message("Multiple spare part SKUs in Org #1 stores are at or below reorder threshold.").category("INVENTORY").build());

        auditLogRepo.save(AuditLogEntity.builder().actorUsername("system@aeromaintain.demo").action("INITIAL_SEED").entityType("SYSTEM").entityId("AEROMAINT").updatedValue("Seeded 2 orgs, 20 aircraft, 50 components, 30 schedules, 40 WOs, 20 inspections, 30 technicians, 100 spare parts, 15 POs").ipAddress("127.0.0.1").build());
        System.out.println("[AeroMaintain Seed] Seeded 2 orgs, 20 aircraft, 50 components, 30 schedules, 40 work orders, 20 inspections, 30 technicians, 100 spare parts, 15 POs.");
    }

    private void createUser(String name, String email, String hash, RoleEntity role, OrganizationEntity org) {
        userRepo.save(UserEntity.builder().fullName(name).email(email).passwordHash(hash).organization(org).active(true).roles(Set.of(role)).build());
    }
}

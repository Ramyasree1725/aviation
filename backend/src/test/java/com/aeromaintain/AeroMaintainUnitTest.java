package com.aeromaintain;

import com.aeromaintain.dto.AeroDtos.*;
import com.aeromaintain.entity.FleetMaintenanceEntities.WorkOrderEntity;
import com.aeromaintain.entity.IdentityOrgEntities.OrganizationEntity;
import com.aeromaintain.entity.SupplyProcurementEntities.*;
import com.aeromaintain.enums.*;
import com.aeromaintain.exception.AeroExceptions.BadRequestException;
import com.aeromaintain.exception.AeroExceptions.ResourceNotFoundException;
import com.aeromaintain.repository.AeroRepositories.*;
import com.aeromaintain.service.impl.FleetAndWorkOrderServiceImpl;
import com.aeromaintain.service.impl.InspectionWorkforceInventoryServiceImpl;
import com.aeromaintain.util.AuditHelper;
import com.aeromaintain.validation.AeroValidators;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AeroMaintainUnitTest {

    @Mock private SparePartRepo partRepo;
    @Mock private OrganizationRepo orgRepo;
    @Mock private InventoryRepo invRepo;
    @Mock private InventoryMovementRepo moveRepo;
    @Mock private NotificationRepo notifRepo;
    @Mock private AuditHelper auditHelper;
    @Mock private AeroValidators validators;
    @InjectMocks private InspectionWorkforceInventoryServiceImpl inventoryService;

    @Mock private WorkOrderRepo workOrderRepo;
    @Mock private EmployeeRepo empRepo;
    @InjectMocks private FleetAndWorkOrderServiceImpl fleetService;

    @Test
    void rejectsNegativeSparePartStock() {
        OrganizationEntity org = OrganizationEntity.builder().id(1L).code("ORG-SKY").name("SkyLine").build();
        SparePartEntity part = SparePartEntity.builder().id(1L).partNumber("PN-1").unitCost(BigDecimal.TEN).reorderLevel(5).build();
        InventoryEntity inv = InventoryEntity.builder().id(1L).organization(org).sparePart(part).quantityAvailable(2).quantityReserved(0).build();

        when(partRepo.findById(1L)).thenReturn(Optional.of(part));
        when(orgRepo.findById(1L)).thenReturn(Optional.of(org));
        when(invRepo.findBySparePartIdAndOrganizationId(1L, 1L)).thenReturn(Optional.of(inv));

        StockAdjustRequest req = new StockAdjustRequest(1L, 1L, StockMovementType.ISSUE, -10, "WO-1", "Over-issue");
        assertThrows(BadRequestException.class, () -> inventoryService.adjustStock(req));
    }

    @Test
    void rejectsUnregisteredEmployeeOnWorkOrderAssignment() {
        WorkOrderEntity wo = WorkOrderEntity.builder().id(1L).workOrderNumber("WO-1").status(WorkOrderStatus.APPROVED)
            .plannedStartDate(LocalDate.now()).plannedCompletionDate(LocalDate.now().plusDays(1)).build();
        when(workOrderRepo.findById(1L)).thenReturn(Optional.of(wo));
        when(empRepo.existsById(9999L)).thenReturn(false);

        WorkOrderAssignRequest assign = new WorkOrderAssignRequest(9999L, "Lead Tech", "Assigned");
        assertThrows(ResourceNotFoundException.class, () -> fleetService.assignWorkOrder(1L, assign));
    }
}

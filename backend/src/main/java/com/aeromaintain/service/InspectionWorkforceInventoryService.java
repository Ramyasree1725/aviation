package com.aeromaintain.service;

import com.aeromaintain.dto.AeroDtos.*;
import com.aeromaintain.enums.InspectionStatus;
import com.aeromaintain.enums.PurchaseOrderStatus;
import com.aeromaintain.enums.PurchaseRequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface InspectionWorkforceInventoryService {
    List<InspectionDto> listInspections(Long orgId);
    InspectionDto createInspection(InspectionCreate request);
    InspectionDto updateInspectionStatus(Long id, InspectionStatus status);
    void addInspectionFinding(Long inspectionId, InspectionFindingCreate finding);
    List<CorrectiveActionDto> listCorrectiveActions(Long orgId);
    CorrectiveActionDto createCorrectiveAction(CorrectiveActionCreate request);
    Page<EmployeeDto> listEmployees(Long orgId, Pageable pageable);
    EmployeeDto createEmployee(EmployeeCreate request);
    List<QualificationDto> listQualifications();
    List<DepartmentDto> listDepartments(Long orgId);
    List<SparePartDto> listSpareParts();
    SparePartDto createSparePart(SparePartCreate request);
    List<InventoryDto> listInventory(Long orgId);
    InventoryDto adjustStock(StockAdjustRequest request);
    List<InventoryMovementDto> listMovements();
    List<SupplierDto> listSuppliers();
    SupplierDto createSupplier(SupplierCreate request);
    List<PurchaseRequestDto> listPurchaseRequests(Long orgId);
    PurchaseRequestDto createPurchaseRequest(PurchaseRequestCreate request);
    PurchaseRequestDto updatePrStatus(Long id, PurchaseRequestStatus status);
    List<PurchaseOrderDto> listPurchaseOrders(Long orgId);
    PurchaseOrderDto createPurchaseOrder(PurchaseOrderCreate request);
    PurchaseOrderDto updatePoStatus(Long id, PurchaseOrderStatus status);
    GoodsReceiptDto receiveGoods(Long poId, GrnRequest request);
}

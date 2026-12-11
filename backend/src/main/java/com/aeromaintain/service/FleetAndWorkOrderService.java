package com.aeromaintain.service;

import com.aeromaintain.dto.AeroDtos.*;
import com.aeromaintain.enums.WorkOrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface FleetAndWorkOrderService {
    List<AircraftModelDto> listModels();
    Page<AircraftDto> listAircraft(Long orgId, Pageable pageable);
    AircraftDto registerAircraft(AircraftRequest request);
    AircraftDto updateAircraft(Long id, AircraftRequest request);
    AircraftDto updateAvailability(Long aircraftId, AvailabilityUpdateRequest request);
    List<AvailabilityHistoryDto> listAvailabilityHistory(Long aircraftId);
    List<ComponentDto> listComponents(Long aircraftId);
    ComponentDto registerComponent(ComponentRequest request);
    ComponentDto recordComponentRemoval(Long componentId, String removalRecordRef, String notes);
    List<ComponentHistoryDto> listComponentHistory(Long componentId);
    List<ScheduleDto> listSchedules(Long orgId);
    ScheduleDto createSchedule(ScheduleCreate request);
    List<MaintenanceRequestDto> listMaintenanceRequests(Long orgId);
    MaintenanceRequestDto createMaintenanceRequest(MaintenanceRequestCreate request);
    Page<WorkOrderDto> listWorkOrders(Long orgId, Pageable pageable);
    WorkOrderDto createWorkOrder(WorkOrderCreate request);
    WorkOrderDto assignWorkOrder(Long workOrderId, WorkOrderAssignRequest request);
    WorkOrderDto transitionWorkOrder(Long workOrderId, WorkOrderStatus status);
}

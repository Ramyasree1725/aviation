package com.aeromaintain.service.impl;

import com.aeromaintain.dto.AeroDtos.*;
import com.aeromaintain.entity.ComplianceFinanceAuditEntities.AircraftAvailabilityRecordEntity;
import com.aeromaintain.entity.FleetMaintenanceEntities.*;
import com.aeromaintain.entity.IdentityOrgEntities.*;
import com.aeromaintain.enums.WorkOrderStatus;
import com.aeromaintain.exception.AeroExceptions.*;
import com.aeromaintain.mapper.AeroMapper;
import com.aeromaintain.repository.AeroRepositories.*;
import com.aeromaintain.service.FleetAndWorkOrderService;
import com.aeromaintain.util.AuditHelper;
import com.aeromaintain.validation.AeroValidators;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class FleetAndWorkOrderServiceImpl implements FleetAndWorkOrderService {
    private final AircraftModelRepo modelRepo;
    private final AircraftRepo aircraftRepo;
    private final OrganizationRepo orgRepo;
    private final DepartmentRepo deptRepo;
    private final AircraftComponentRepo componentRepo;
    private final ComponentHistoryRepo compHistoryRepo;
    private final MaintenanceScheduleRepo scheduleRepo;
    private final MaintenanceRequestRepo maintReqRepo;
    private final WorkOrderRepo workOrderRepo;
    private final WorkOrderAssignmentRepo assignmentRepo;
    private final EmployeeRepo employeeRepo;
    private final AvailabilityRecordRepo availabilityRepo;
    private final AuditHelper auditHelper;
    private final AeroValidators validators;

    @Override
    @Transactional(readOnly = true)
    public List<AircraftModelDto> listModels() {
        return modelRepo.findAll().stream()
            .map(m -> new AircraftModelDto(m.getId(), m.getModelCode(), m.getManufacturer(), m.getModelName(), m.getCategory())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AircraftDto> listAircraft(Long orgId, Pageable pageable) {
        Long eff = validators.resolveOrganizationScope(orgId);
        Page<AircraftEntity> page = eff != null ? aircraftRepo.findByOrganizationId(eff, pageable) : aircraftRepo.findAll(pageable);
        return page.map(AeroMapper::toAircraftDto);
    }

    @Override
    public AircraftDto registerAircraft(AircraftRequest req) {
        validators.enforceOrganizationAccess(req.organizationId());
        if (aircraftRepo.existsByOrganizationIdAndRegistrationNumber(req.organizationId(), req.registrationNumber())) {
            throw new ConflictException("Aircraft registration number already exists in organization: " + req.registrationNumber());
        }
        if (aircraftRepo.existsBySerialNumber(req.serialNumber())) {
            throw new ConflictException("Aircraft serial number already exists: " + req.serialNumber());
        }
        OrganizationEntity org = orgRepo.findById(req.organizationId()).orElseThrow(() -> new ResourceNotFoundException("Organization not found"));
        AircraftModelEntity model = modelRepo.findById(req.modelId()).orElseThrow(() -> new ResourceNotFoundException("Aircraft model not found"));

        AircraftEntity saved = aircraftRepo.save(AircraftEntity.builder()
            .registrationNumber(req.registrationNumber())
            .organization(org)
            .model(model)
            .serialNumber(req.serialNumber())
            .operatorName(req.operatorName())
            .manufacturingDate(req.manufacturingDate())
            .registrationDate(req.registrationDate())
            .assignedFacility(req.assignedFacility())
            .build());
        auditHelper.record("REGISTER_AIRCRAFT", "AIRCRAFT", saved.getId().toString(), null, saved.getRegistrationNumber());
        return AeroMapper.toAircraftDto(saved);
    }

    @Override
    public AircraftDto updateAircraft(Long id, AircraftRequest req) {
        AircraftEntity ac = aircraftRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Aircraft not found"));
        validators.enforceOrganizationAccess(ac.getOrganization().getId());
        if (!ac.getRegistrationNumber().equals(req.registrationNumber())
                && aircraftRepo.existsByOrganizationIdAndRegistrationNumber(ac.getOrganization().getId(), req.registrationNumber())) {
            throw new ConflictException("Duplicate registration number in organization");
        }
        ac.setRegistrationNumber(req.registrationNumber());
        ac.setOperatorName(req.operatorName());
        ac.setAssignedFacility(req.assignedFacility());
        AircraftEntity saved = aircraftRepo.save(ac);
        auditHelper.record("UPDATE_AIRCRAFT", "AIRCRAFT", id.toString(), null, saved.getRegistrationNumber());
        return AeroMapper.toAircraftDto(saved);
    }

    @Override
    public AircraftDto updateAvailability(Long aircraftId, AvailabilityUpdateRequest req) {
        AircraftEntity ac = aircraftRepo.findById(aircraftId).orElseThrow(() -> new ResourceNotFoundException("Aircraft not found"));
        validators.enforceOrganizationAccess(ac.getOrganization().getId());
        String prev = ac.getAvailabilityStatus().name();
        ac.setAvailabilityStatus(req.status());
        AircraftEntity saved = aircraftRepo.save(ac);
        availabilityRepo.save(AircraftAvailabilityRecordEntity.builder()
            .aircraft(saved)
            .previousStatus(prev)
            .newStatus(req.status().name())
            .externalApprovalRef(req.externalApprovalRef())
            .changedBy(validators.currentUsername())
            .build());
        auditHelper.record("AIRCRAFT_AVAILABILITY", "AIRCRAFT", aircraftId.toString(), prev, req.status().name() + " (Ref: " + req.externalApprovalRef() + ")");
        return AeroMapper.toAircraftDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvailabilityHistoryDto> listAvailabilityHistory(Long aircraftId) {
        List<AircraftAvailabilityRecordEntity> list = aircraftId != null ? availabilityRepo.findByAircraftIdOrderByChangedAtDesc(aircraftId) : availabilityRepo.findAll();
        return list.stream().map(h -> new AvailabilityHistoryDto(h.getId(), h.getAircraft().getId(), h.getAircraft().getRegistrationNumber(), h.getPreviousStatus(), h.getNewStatus(), h.getExternalApprovalRef(), h.getChangedBy(), h.getChangedAt())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComponentDto> listComponents(Long aircraftId) {
        List<AircraftComponentEntity> list = aircraftId != null ? componentRepo.findByAircraftId(aircraftId) : componentRepo.findAll();
        return list.stream().map(AeroMapper::toComponentDto).toList();
    }

    @Override
    public ComponentDto registerComponent(ComponentRequest req) {
        if (componentRepo.existsBySerialNumber(req.serialNumber())) {
            throw new ConflictException("Component serial number already registered: " + req.serialNumber());
        }
        AircraftEntity ac = null;
        if (req.aircraftId() != null) {
            ac = aircraftRepo.findById(req.aircraftId()).orElseThrow(() -> new ResourceNotFoundException("Aircraft not found"));
            validators.enforceOrganizationAccess(ac.getOrganization().getId());
        }
        AircraftComponentEntity saved = componentRepo.save(AircraftComponentEntity.builder()
            .partNumber(req.partNumber()).serialNumber(req.serialNumber()).componentCategory(req.componentCategory())
            .manufacturer(req.manufacturer()).aircraft(ac).installRecordRef(req.installRecordRef())
            .documentReference(req.documentReference()).adminStatus(ac != null ? "INSTALLED" : "IN_STORE").build());
        compHistoryRepo.save(ComponentHistoryEntity.builder()
            .component(saved).aircraftId(ac != null ? ac.getId() : null).eventType("REGISTERED")
            .referenceCode(req.installRecordRef() != null ? req.installRecordRef() : "REG-" + saved.getId())
            .recordedBy(validators.currentUsername()).notes("Administrative component registration").build());
        auditHelper.record("REGISTER_COMPONENT", "COMPONENT", saved.getId().toString(), null, saved.getSerialNumber());
        return AeroMapper.toComponentDto(saved);
    }

    @Override
    public ComponentDto recordComponentRemoval(Long componentId, String removalRecordRef, String notes) {
        AircraftComponentEntity c = componentRepo.findById(componentId).orElseThrow(() -> new ResourceNotFoundException("Component not found"));
        Long oldAcId = c.getAircraft() != null ? c.getAircraft().getId() : null;
        c.setRemovalRecordRef(removalRecordRef);
        c.setAircraft(null);
        c.setAdminStatus("REMOVED_HOLD");
        AircraftComponentEntity saved = componentRepo.save(c);
        compHistoryRepo.save(ComponentHistoryEntity.builder()
            .component(saved).aircraftId(oldAcId).eventType("REMOVAL_RECORDED")
            .referenceCode(removalRecordRef).recordedBy(validators.currentUsername()).notes(notes).build());
        return AeroMapper.toComponentDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComponentHistoryDto> listComponentHistory(Long componentId) {
        return compHistoryRepo.findByComponentIdOrderByEventAtDesc(componentId).stream()
            .map(h -> new ComponentHistoryDto(h.getId(), h.getComponent().getId(), h.getAircraftId(), h.getEventType(), h.getReferenceCode(), h.getRecordedBy(), h.getNotes(), h.getEventAt())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScheduleDto> listSchedules(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<MaintenanceScheduleEntity> list = eff != null ? scheduleRepo.findByAircraftOrganizationId(eff) : scheduleRepo.findAll();
        return list.stream().map(AeroMapper::toScheduleDto).toList();
    }

    @Override
    public ScheduleDto createSchedule(ScheduleCreate req) {
        AircraftEntity ac = aircraftRepo.findById(req.aircraftId()).orElseThrow(() -> new ResourceNotFoundException("Aircraft not found"));
        validators.enforceOrganizationAccess(ac.getOrganization().getId());
        MaintenanceScheduleEntity saved = scheduleRepo.save(MaintenanceScheduleEntity.builder()
            .scheduleCode("SCH-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .aircraft(ac).plannedDate(req.plannedDate()).taskReference(req.taskReference())
            .approvedDocReference(req.approvedDocReference()).priority(req.priority()).status("SCHEDULED").build());
        auditHelper.record("CREATE_SCHEDULE", "MAINTENANCE_SCHEDULE", saved.getId().toString(), null, saved.getScheduleCode());
        return AeroMapper.toScheduleDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaintenanceRequestDto> listMaintenanceRequests(Long orgId) {
        Long eff = validators.resolveOrganizationScope(orgId);
        List<MaintenanceRequestEntity> list = eff != null ? maintReqRepo.findByAircraftOrganizationId(eff) : maintReqRepo.findAll();
        return list.stream().map(AeroMapper::toMaintRequestDto).toList();
    }

    @Override
    public MaintenanceRequestDto createMaintenanceRequest(MaintenanceRequestCreate req) {
        AircraftEntity ac = aircraftRepo.findById(req.aircraftId()).orElseThrow(() -> new ResourceNotFoundException("Aircraft not found"));
        validators.enforceOrganizationAccess(ac.getOrganization().getId());
        MaintenanceRequestEntity saved = maintReqRepo.save(MaintenanceRequestEntity.builder()
            .requestNumber("MR-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .aircraft(ac).category(req.category()).priority(req.priority()).description(req.description())
            .approvedDocRef(req.approvedDocRef()).requestedBy(validators.currentUsername()).status("SUBMITTED").build());
        auditHelper.record("CREATE_MAINT_REQUEST", "MAINTENANCE_REQUEST", saved.getId().toString(), null, saved.getRequestNumber());
        return AeroMapper.toMaintRequestDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<WorkOrderDto> listWorkOrders(Long orgId, Pageable pageable) {
        Long eff = validators.resolveOrganizationScope(orgId);
        Page<WorkOrderEntity> page = eff != null ? workOrderRepo.findByAircraftOrganizationId(eff, pageable) : workOrderRepo.findAll(pageable);
        return page.map(AeroMapper::toWorkOrderDto);
    }

    @Override
    public WorkOrderDto createWorkOrder(WorkOrderCreate req) {
        AircraftEntity ac = aircraftRepo.findById(req.aircraftId())
            .orElseThrow(() -> new ResourceNotFoundException("Work order must reference a valid registered aircraft"));
        validators.enforceOrganizationAccess(ac.getOrganization().getId());
        MaintenanceRequestEntity mr = req.requestId() != null ? maintReqRepo.findById(req.requestId()).orElse(null) : null;
        DepartmentEntity dept = req.departmentId() != null ? deptRepo.findById(req.departmentId()).orElse(null) : null;

        WorkOrderEntity saved = workOrderRepo.save(WorkOrderEntity.builder()
            .workOrderNumber("WO-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
            .aircraft(ac).request(mr).category(req.category()).priority(req.priority()).department(dept)
            .plannedStartDate(req.plannedStartDate()).plannedCompletionDate(req.plannedCompletionDate())
            .description(req.description()).supportingDocRef(req.supportingDocRef()).status(WorkOrderStatus.SUBMITTED).build());
        auditHelper.record("CREATE_WORK_ORDER", "WORK_ORDER", saved.getId().toString(), null, saved.getWorkOrderNumber());
        return AeroMapper.toWorkOrderDto(saved);
    }

    @Override
    public WorkOrderDto assignWorkOrder(Long workOrderId, WorkOrderAssignRequest req) {
        WorkOrderEntity wo = workOrderRepo.findById(workOrderId).orElseThrow(() -> new ResourceNotFoundException("Work order not found"));
        if (!employeeRepo.existsById(req.employeeId())) {
            throw new ResourceNotFoundException("Work order assignment must reference registered personnel ID " + req.employeeId());
        }
        assignmentRepo.save(WorkOrderAssignmentEntity.builder()
            .workOrder(wo).employeeId(req.employeeId()).assignedRole(req.assignedRole()).progressNotes(req.progressNotes()).build());
        if (wo.getStatus() == WorkOrderStatus.APPROVED || wo.getStatus() == WorkOrderStatus.SUBMITTED) {
            wo.setStatus(WorkOrderStatus.ASSIGNED);
            workOrderRepo.save(wo);
        }
        auditHelper.record("ASSIGN_WORK_ORDER", "WORK_ORDER", workOrderId.toString(), null, "Assigned employee #" + req.employeeId());
        return AeroMapper.toWorkOrderDto(wo);
    }

    @Override
    public WorkOrderDto transitionWorkOrder(Long workOrderId, WorkOrderStatus status) {
        WorkOrderEntity wo = workOrderRepo.findById(workOrderId).orElseThrow(() -> new ResourceNotFoundException("Work order not found"));
        validators.enforceOrganizationAccess(wo.getAircraft().getOrganization().getId());
        if (wo.getStatus() == WorkOrderStatus.CLOSED || wo.getStatus() == WorkOrderStatus.CANCELLED) {
            throw new ConflictException("Historical closed/cancelled work order records cannot be overwritten");
        }
        String prev = wo.getStatus().name();
        wo.setStatus(status);
        if (status == WorkOrderStatus.APPROVED || status == WorkOrderStatus.CLOSED) {
            wo.setApprovedBy(validators.currentUsername());
        }
        if (status == WorkOrderStatus.CLOSED) {
            wo.setActualCompletionDate(LocalDate.now());
        }
        WorkOrderEntity saved = workOrderRepo.save(wo);
        auditHelper.record("UPDATE_WORK_ORDER", "WORK_ORDER", workOrderId.toString(), prev, status.name());
        return AeroMapper.toWorkOrderDto(saved);
    }
}

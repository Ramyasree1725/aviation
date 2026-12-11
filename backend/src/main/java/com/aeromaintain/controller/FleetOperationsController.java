package com.aeromaintain.controller;

import com.aeromaintain.dto.AeroDtos.*;
import com.aeromaintain.enums.*;
import com.aeromaintain.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class FleetOperationsController {
    private final AuthService authService;
    private final FleetAndWorkOrderService fleetService;

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("success", true, "status", "UP", "service", "AeroMaintain Enterprise AMMS API");
    }

    @PostMapping("/auth/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok("Login successful", authService.login(req));
    }

    @GetMapping("/auth/me")
    public ApiResponse<AuthUserDto> me() {
        return ApiResponse.ok(authService.currentProfile());
    }

    @PostMapping("/auth/password-reset-request")
    public ApiResponse<String> resetReq(@RequestParam String email) {
        return ApiResponse.ok("Reset token generated", authService.requestPasswordReset(email));
    }

    @PostMapping("/auth/password-reset")
    public ApiResponse<Void> resetComplete(@Valid @RequestBody PasswordResetRequest req) {
        authService.completePasswordReset(req);
        return ApiResponse.ok("Password updated", null);
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<List<AuthUserDto>> listUsers() {
        return ApiResponse.ok(authService.listUsers());
    }

    @PostMapping("/users")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<AuthUserDto>> createUser(@Valid @RequestBody CreateUserRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("User provisioned", authService.createUser(req)));
    }

    @PutMapping("/users/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ApiResponse<AuthUserDto> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest req) {
        return ApiResponse.ok("User updated", authService.updateUser(id, req));
    }

    @GetMapping("/organizations")
    public ApiResponse<List<OrganizationDto>> listOrgs() {
        return ApiResponse.ok(authService.listOrganizations());
    }

    // Aircraft & Models
    @GetMapping("/aircraft/models")
    public ApiResponse<List<AircraftModelDto>> listModels() {
        return ApiResponse.ok(fleetService.listModels());
    }

    @GetMapping("/aircraft")
    public ApiResponse<Page<AircraftDto>> listAircraft(
            @RequestParam(required = false) Long orgId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return ApiResponse.ok(fleetService.listAircraft(orgId, PageRequest.of(page, size, Sort.by("registrationNumber").ascending())));
    }

    @PostMapping("/aircraft")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MAINTENANCE_MANAGER')")
    public ResponseEntity<ApiResponse<AircraftDto>> registerAircraft(@Valid @RequestBody AircraftRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Aircraft registered", fleetService.registerAircraft(req)));
    }

    @PutMapping("/aircraft/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MAINTENANCE_MANAGER')")
    public ApiResponse<AircraftDto> updateAircraft(@PathVariable Long id, @Valid @RequestBody AircraftRequest req) {
        return ApiResponse.ok("Aircraft updated", fleetService.updateAircraft(id, req));
    }

    @GetMapping("/aircraft-availability")
    public ApiResponse<List<AvailabilityHistoryDto>> listAvailabilityHistory(@RequestParam(required = false) Long aircraftId) {
        return ApiResponse.ok(fleetService.listAvailabilityHistory(aircraftId));
    }

    @PatchMapping("/aircraft-availability/{aircraftId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MAINTENANCE_MANAGER','QUALITY_MANAGER')")
    public ApiResponse<AircraftDto> updateAvailability(@PathVariable Long aircraftId, @Valid @RequestBody AvailabilityUpdateRequest req) {
        return ApiResponse.ok("Aircraft availability updated with external reference", fleetService.updateAvailability(aircraftId, req));
    }

    // Components
    @GetMapping("/components")
    public ApiResponse<List<ComponentDto>> listComponents(@RequestParam(required = false) Long aircraftId) {
        return ApiResponse.ok(fleetService.listComponents(aircraftId));
    }

    @PostMapping("/components")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MAINTENANCE_MANAGER','AIRCRAFT_ENGINEER','INVENTORY_MANAGER')")
    public ResponseEntity<ApiResponse<ComponentDto>> registerComponent(@Valid @RequestBody ComponentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Component registered", fleetService.registerComponent(req)));
    }

    @PatchMapping("/components/{id}/remove")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MAINTENANCE_MANAGER','AIRCRAFT_ENGINEER')")
    public ApiResponse<ComponentDto> removeComponent(@PathVariable Long id, @RequestParam String removalRecordRef, @RequestParam(required = false) String notes) {
        return ApiResponse.ok("Component removal recorded", fleetService.recordComponentRemoval(id, removalRecordRef, notes));
    }

    @GetMapping("/components/{id}/history")
    public ApiResponse<List<ComponentHistoryDto>> listComponentHistory(@PathVariable Long id) {
        return ApiResponse.ok(fleetService.listComponentHistory(id));
    }

    // Maintenance Schedules, Requests & Work Orders
    @GetMapping("/maintenance-schedules")
    public ApiResponse<List<ScheduleDto>> listSchedules(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(fleetService.listSchedules(orgId));
    }

    @PostMapping("/maintenance-schedules")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MAINTENANCE_MANAGER','AIRCRAFT_ENGINEER')")
    public ResponseEntity<ApiResponse<ScheduleDto>> createSchedule(@Valid @RequestBody ScheduleCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Maintenance schedule created", fleetService.createSchedule(req)));
    }

    @GetMapping("/maintenance-requests")
    public ApiResponse<List<MaintenanceRequestDto>> listRequests(@RequestParam(required = false) Long orgId) {
        return ApiResponse.ok(fleetService.listMaintenanceRequests(orgId));
    }

    @PostMapping("/maintenance-requests")
    public ResponseEntity<ApiResponse<MaintenanceRequestDto>> createRequest(@Valid @RequestBody MaintenanceRequestCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Maintenance request submitted", fleetService.createMaintenanceRequest(req)));
    }

    @GetMapping("/work-orders")
    public ApiResponse<Page<WorkOrderDto>> listWorkOrders(
            @RequestParam(required = false) Long orgId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return ApiResponse.ok(fleetService.listWorkOrders(orgId, PageRequest.of(page, size, Sort.by("plannedStartDate").descending())));
    }

    @PostMapping("/work-orders")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MAINTENANCE_MANAGER','AIRCRAFT_ENGINEER')")
    public ResponseEntity<ApiResponse<WorkOrderDto>> createWorkOrder(@Valid @RequestBody WorkOrderCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Work order generated", fleetService.createWorkOrder(req)));
    }

    @PostMapping("/work-orders/{id}/assign")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MAINTENANCE_MANAGER')")
    public ApiResponse<WorkOrderDto> assignWorkOrder(@PathVariable Long id, @Valid @RequestBody WorkOrderAssignRequest req) {
        return ApiResponse.ok("Personnel assigned to work order", fleetService.assignWorkOrder(id, req));
    }

    @PatchMapping("/work-orders/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','MAINTENANCE_MANAGER','AIRCRAFT_ENGINEER','QUALITY_MANAGER','TECHNICIAN')")
    public ApiResponse<WorkOrderDto> transitionWorkOrder(@PathVariable Long id, @RequestParam WorkOrderStatus status) {
        return ApiResponse.ok("Work order transitioned to " + status, fleetService.transitionWorkOrder(id, status));
    }
}

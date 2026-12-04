package com.gestetner.servvista.Controllers;

import com.gestetner.servvista.Dto.identity.*;
import com.gestetner.servvista.Service.StaffUserService;
import com.gestetner.servvista.Service.UserService;
import com.gestetner.servvista.Service.TechnicianPerformanceService;
import com.gestetner.servvista.Dto.technician.TechnicianPerformanceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "User account management endpoints")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;
    private final StaffUserService staffUserService;
    private final TechnicianPerformanceService technicianPerformanceService;

    public UserController(UserService userService, StaffUserService staffUserService,
            TechnicianPerformanceService technicianPerformanceService) {
        this.userService = userService;
        this.staffUserService = staffUserService;
        this.technicianPerformanceService = technicianPerformanceService;
    }

    @PostMapping
    @Operation(summary = "Create a user account")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User created"),
            @ApiResponse(responseCode = "400", description = "Invalid user details"),
            @ApiResponse(responseCode = "409", description = "Email or another unique value already exists")
    })
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }

    @PostMapping("/technician")
    @Operation(summary = "Create a technician user and technician profile")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Technician user created"),
            @ApiResponse(responseCode = "400", description = "Invalid details"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "409", description = "Email or technician code already exists")
    })
    public ResponseEntity<TechnicianUserResponse> createTechnician(
            @Valid @RequestBody CreateTechnicianUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(staffUserService.createTechnician(request));
    }

    @PostMapping("/coordinator")
    @Operation(summary = "Create a coordinator user and coordinator profile")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Coordinator user created"),
            @ApiResponse(responseCode = "400", description = "Invalid details"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    public ResponseEntity<CoordinatorUserResponse> createCoordinator(
            @Valid @RequestBody CreateCoordinatorUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(staffUserService.createCoordinator(request));
    }

    @PostMapping("/finance")
    @Operation(summary = "Create a finance user and finance profile")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Finance user created"),
            @ApiResponse(responseCode = "400", description = "Invalid details"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    public ResponseEntity<FinanceUserResponse> createFinance(
            @Valid @RequestBody CreateFinanceUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(staffUserService.createFinance(request));
    }

    @PostMapping("/stores-user")
    @Operation(summary = "Create a stores user and stores profile")
    public ResponseEntity<StoresUserResponse> createStoresUser(
            @Valid @RequestBody CreateStoresUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(staffUserService.createStoresUser(request));
    }

    @PostMapping("/salesman")
    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @Operation(summary = "Create a salesman user and salesman profile")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Salesman user created"),
            @ApiResponse(responseCode = "400", description = "Invalid details"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "409", description = "Email or salesman code already exists")
    })
    public ResponseEntity<SalesmanUserResponse> createSalesman(
            @Valid @RequestBody CreateSalesmanUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(staffUserService.createSalesman(request));
    }

    @GetMapping("/technician")
    @Operation(summary = "Get all technician users")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Technician users returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required")
    })
    public ResponseEntity<List<TechnicianUserResponse>> getTechnicians() {
        return ResponseEntity.ok(staffUserService.getTechnicians());
    }

    @GetMapping("/technician/{technicianId}")
    @Operation(summary = "Get a technician user by technician ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Technician returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Technician not found")
    })
    public ResponseEntity<TechnicianUserResponse> getTechnician(@PathVariable Long technicianId) {
        return ResponseEntity.ok(staffUserService.getTechnician(technicianId));
    }

    @GetMapping("/technician/{technicianId}/performance")
    @Operation(summary = "Get technician service visit and breakdown performance")
    public ResponseEntity<TechnicianPerformanceResponse> getTechnicianPerformance(
            @PathVariable Long technicianId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(technicianPerformanceService.get(technicianId, fromDate, toDate));
    }

    @GetMapping("/coordinator")
    @Operation(summary = "Get all coordinator users")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coordinator users returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required")
    })
    public ResponseEntity<List<CoordinatorUserResponse>> getCoordinators() {
        return ResponseEntity.ok(staffUserService.getCoordinators());
    }

    @GetMapping("/coordinator/{coordinatorId}")
    @Operation(summary = "Get a coordinator user by coordinator ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coordinator returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Coordinator not found")
    })
    public ResponseEntity<CoordinatorUserResponse> getCoordinator(@PathVariable Long coordinatorId) {
        return ResponseEntity.ok(staffUserService.getCoordinator(coordinatorId));
    }

    @GetMapping("/finance")
    @Operation(summary = "Get all finance users")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Finance users returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required")
    })
    public ResponseEntity<List<FinanceUserResponse>> getFinanceUsers() {
        return ResponseEntity.ok(staffUserService.getFinanceUsers());
    }

    @GetMapping("/finance/{financeId}")
    @Operation(summary = "Get a finance user by finance ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Finance user returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Finance profile not found")
    })
    public ResponseEntity<FinanceUserResponse> getFinance(@PathVariable Long financeId) {
        return ResponseEntity.ok(staffUserService.getFinance(financeId));
    }

    @GetMapping("/stores-user")
    @Operation(summary = "Get all stores users")
    public ResponseEntity<List<StoresUserResponse>> getStoresUsers() {
        return ResponseEntity.ok(staffUserService.getStoresUsers());
    }

    @GetMapping("/stores-user/{storesUserId}")
    @Operation(summary = "Get a stores user by stores user ID")
    public ResponseEntity<StoresUserResponse> getStoresUser(@PathVariable Long storesUserId) {
        return ResponseEntity.ok(staffUserService.getStoresUser(storesUserId));
    }

    @GetMapping("/salesman")
    @Operation(summary = "Get all salesman users")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salesman users returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required")
    })
    public ResponseEntity<List<SalesmanUserResponse>> getSalesmen() {
        return ResponseEntity.ok(staffUserService.getSalesmen());
    }

    @GetMapping("/salesman/{salesmanId}")
    @Operation(summary = "Get a salesman user by salesman ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salesman returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Salesman not found")
    })
    public ResponseEntity<SalesmanUserResponse> getSalesman(@PathVariable Long salesmanId) {
        return ResponseEntity.ok(staffUserService.getSalesman(salesmanId));
    }

    @PutMapping("/technician/{technicianId}")
    @Operation(summary = "Update a technician user and profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Technician updated"),
            @ApiResponse(responseCode = "400", description = "Invalid details"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Technician not found"),
            @ApiResponse(responseCode = "409", description = "Email or technician code already exists")
    })
    public ResponseEntity<TechnicianUserResponse> updateTechnician(
            @PathVariable Long technicianId,
            @Valid @RequestBody UpdateTechnicianUserRequest request) {
        return ResponseEntity.ok(staffUserService.updateTechnician(technicianId, request));
    }

    @DeleteMapping("/technician/{technicianId}")
    @Operation(summary = "Delete a technician user and profile")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Technician deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Technician not found"),
            @ApiResponse(responseCode = "409", description = "Technician is referenced by another record")
    })
    public ResponseEntity<Void> deleteTechnician(@PathVariable Long technicianId) {
        staffUserService.deleteTechnician(technicianId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/coordinator/{coordinatorId}")
    @Operation(summary = "Update a coordinator user and profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Coordinator updated"),
            @ApiResponse(responseCode = "400", description = "Invalid details"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Coordinator not found"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    public ResponseEntity<CoordinatorUserResponse> updateCoordinator(
            @PathVariable Long coordinatorId,
            @Valid @RequestBody UpdateCoordinatorUserRequest request) {
        return ResponseEntity.ok(staffUserService.updateCoordinator(coordinatorId, request));
    }

    @DeleteMapping("/coordinator/{coordinatorId}")
    @Operation(summary = "Delete a coordinator user and profile")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Coordinator deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Coordinator not found"),
            @ApiResponse(responseCode = "409", description = "Coordinator is referenced by another record")
    })
    public ResponseEntity<Void> deleteCoordinator(@PathVariable Long coordinatorId) {
        staffUserService.deleteCoordinator(coordinatorId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/finance/{financeId}")
    @Operation(summary = "Update a finance user and profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Finance user updated"),
            @ApiResponse(responseCode = "400", description = "Invalid details"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Finance profile not found"),
            @ApiResponse(responseCode = "409", description = "Email already exists")
    })
    public ResponseEntity<FinanceUserResponse> updateFinance(
            @PathVariable Long financeId,
            @Valid @RequestBody UpdateFinanceUserRequest request) {
        return ResponseEntity.ok(staffUserService.updateFinance(financeId, request));
    }

    @DeleteMapping("/finance/{financeId}")
    @Operation(summary = "Delete a finance user and profile")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Finance user deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Finance profile not found"),
            @ApiResponse(responseCode = "409", description = "Finance user is referenced by another record")
    })
    public ResponseEntity<Void> deleteFinance(@PathVariable Long financeId) {
        staffUserService.deleteFinance(financeId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/stores-user/{storesUserId}")
    @Operation(summary = "Update a stores user and profile")
    public ResponseEntity<StoresUserResponse> updateStoresUser(
            @PathVariable Long storesUserId,
            @Valid @RequestBody UpdateStoresUserRequest request) {
        return ResponseEntity.ok(staffUserService.updateStoresUser(storesUserId, request));
    }

    @DeleteMapping("/stores-user/{storesUserId}")
    @Operation(summary = "Delete a stores user and profile")
    public ResponseEntity<Void> deleteStoresUser(@PathVariable Long storesUserId) {
        staffUserService.deleteStoresUser(storesUserId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/salesman/{salesmanId}")
    @Operation(summary = "Update a salesman user and profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Salesman updated"),
            @ApiResponse(responseCode = "400", description = "Invalid details"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Salesman not found"),
            @ApiResponse(responseCode = "409", description = "Email or salesman code already exists")
    })
    public ResponseEntity<SalesmanUserResponse> updateSalesman(
            @PathVariable Long salesmanId,
            @Valid @RequestBody UpdateSalesmanUserRequest request) {
        return ResponseEntity.ok(staffUserService.updateSalesman(salesmanId, request));
    }

    @DeleteMapping("/salesman/{salesmanId}")
    @Operation(summary = "Delete a salesman user and profile")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Salesman deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication required"),
            @ApiResponse(responseCode = "403", description = "ADMIN role required"),
            @ApiResponse(responseCode = "404", description = "Salesman not found"),
            @ApiResponse(responseCode = "409", description = "Salesman is referenced by another record")
    })
    public ResponseEntity<Void> deleteSalesman(@PathVariable Long salesmanId) {
        staffUserService.deleteSalesman(salesmanId);
        return ResponseEntity.noContent().build();
    }
}

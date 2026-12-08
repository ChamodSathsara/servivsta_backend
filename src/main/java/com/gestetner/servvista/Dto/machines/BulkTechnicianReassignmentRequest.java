package com.gestetner.servvista.Dto.machines;

import com.gestetner.servvista.Models.Enums.Machines.TechnicianAssignmentRole;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.util.List;

public record BulkTechnicianReassignmentRequest(
        @NotNull TechnicianAssignmentRole assignmentRole,
        @NotEmpty List<@NotNull @Positive Long> machineIds,
        @NotNull @Positive Long targetTechnicianId,
        @NotNull LocalDate effectiveDate,
        @NotNull @Positive Long performedBy,
        String reason
) {}

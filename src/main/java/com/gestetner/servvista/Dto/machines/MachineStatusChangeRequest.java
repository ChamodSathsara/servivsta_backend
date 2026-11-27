package com.gestetner.servvista.Dto.machines;

import com.gestetner.servvista.Models.Enums.Machines.MachineStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MachineStatusChangeRequest(
        @NotNull MachineStatus status,
        @NotNull @Positive Long performedBy,
        @NotBlank String reason
) {}

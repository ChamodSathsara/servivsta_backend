package com.gestetner.servvista.Dto.machines;

import com.gestetner.servvista.Models.Enums.Machines.TechnicianAssignmentRole;

public record BulkTechnicianReassignmentResponse(
        TechnicianAssignmentRole assignmentRole,
        Long sourceTechnicianId,
        Long targetTechnicianId,
        int reassignedMachines
) {}

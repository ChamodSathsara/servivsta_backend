package com.gestetner.servvista.Dto.machines;

import com.gestetner.servvista.Models.Enums.Organization.Company;
import com.gestetner.servvista.Models.Enums.Organization.Division;

public record TechnicianMachineBaseResponse(
        Long machineId,
        String machineReferenceNumber,
        String serialNumber,
        String modelNumber,
        Long customerId,
        String customerName,
        String siteName,
        Company company,
        Division division,
        Long mainTechnicianId,
        String mainTechnicianCode,
        Long serviceTechnicianId
) {}

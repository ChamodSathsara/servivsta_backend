package com.gestetner.servvista.Dto.reports;

import com.gestetner.servvista.Models.Enums.Agreements.AgreementType;
import com.gestetner.servvista.Models.Enums.Organization.Company;

import java.time.LocalDate;

public record ServiceScheduleReportRow(
        Long serviceScheduleId,
        AgreementType serviceType,
        Company company,
        String customerCode,
        String customerName,
        String addressLine1,
        String addressLine2,
        String addressLine3,
        String telephone,
        String modelNumber,
        String serialNumber,
        String machineReferenceNumber,
        LocalDate machineInstallDate,
        LocalDate agreementStartDate,
        LocalDate expectedVisitDate,
        Integer visitNumber) {
}

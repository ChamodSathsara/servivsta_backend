package com.gestetner.servvista.Dto.reports;

import com.gestetner.servvista.Models.Enums.Organization.Company;

import java.util.List;

public record ServiceScheduleReportOptions(List<Company> companies) {
}

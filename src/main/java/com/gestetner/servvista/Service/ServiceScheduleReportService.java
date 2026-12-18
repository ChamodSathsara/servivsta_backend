package com.gestetner.servvista.Service;

import com.gestetner.servvista.Dto.reports.ServiceScheduleReportOptions;
import com.gestetner.servvista.Dto.reports.ServiceScheduleReportResponse;
import com.gestetner.servvista.Dto.reports.ServiceScheduleReportRow;
import com.gestetner.servvista.Models.Enums.Agreements.AgreementType;
import com.gestetner.servvista.Models.Enums.Organization.Company;
import com.gestetner.servvista.Models.entity.identity.Technician;
import com.gestetner.servvista.Repositories.identity.TechnicianRepository;
import com.gestetner.servvista.Repositories.services.ServiceScheduleRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.*;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ServiceScheduleReportService {
    private static final Font TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
    private static final Font HEADING = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
    private static final Font DETAIL_LABEL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7);
    private static final Font BODY = FontFactory.getFont(FontFactory.HELVETICA, 7);
    private static final Font SMALL = FontFactory.getFont(FontFactory.HELVETICA, 6);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ServiceScheduleRepository schedules;
    private final TechnicianRepository technicians;

    public ServiceScheduleReportService(ServiceScheduleRepository schedules, TechnicianRepository technicians) {
        this.schedules = schedules;
        this.technicians = technicians;
    }

    public ServiceScheduleReportResponse report(String techCode, Company company, YearMonth month) {
        Technician technician = technicianByCode(techCode);
        return build(technician, company, month);
    }

    public ServiceScheduleReportResponse reportForUser(Long userId, Company company, YearMonth month) {
        Technician technician = technicians.findByUserId(userId).orElseThrow(() ->
                new AccessDeniedException("The authenticated user does not have a technician profile"));
        return build(technician, company, month);
    }

    public ServiceScheduleReportOptions optionsForUser(Long userId) {
        Technician technician = technicians.findByUserId(userId).orElseThrow(() ->
                new AccessDeniedException("The authenticated user does not have a technician profile"));
        return new ServiceScheduleReportOptions(schedules.findAssignedCompanies(technician.getTechnicianId()));
    }

    public byte[] pdf(ServiceScheduleReportResponse report) {
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 24, 24, 28, 28);
            PdfWriter writer = PdfWriter.getInstance(document, output);
            writer.setPageEvent(new Footer());
            document.open();
            addHeader(document, report);
            addSummary(document, report);
            document.newPage();
            int index = 0;
            for (ServiceScheduleReportRow row : report.visits()) {
                addSlip(document, row, ++index);
                if (index % 4 == 0 && index < report.totalVisits()) document.newPage();
            }
            if (report.visits().isEmpty()) document.add(new Paragraph("No service visits found.", BODY));
            document.close();
            return output.toByteArray();
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to generate service schedule PDF report", exception);
        }
    }

    private ServiceScheduleReportResponse build(Technician technician, Company company, YearMonth month) {
        if (company == null) throw new IllegalArgumentException("company is required");
        if (month == null) throw new IllegalArgumentException("month is required");
        List<ServiceScheduleReportRow> rows = schedules.findMonthlyScheduleReport(
                technician.getTechnicianId(), company, month.atDay(1), month.atEndOfMonth());
        return new ServiceScheduleReportResponse(technician.getTechCode(), technician.getTechnicianName(),
                company, month.toString(), rows.size(), rows);
    }

    private Technician technicianByCode(String techCode) {
        if (techCode == null || techCode.isBlank()) throw new IllegalArgumentException("techCode is required");
        return technicians.findByTechCodeIgnoreCase(techCode.trim()).orElseThrow(() ->
                new EntityNotFoundException("Technician " + techCode.trim() + " was not found"));
    }

    private void addHeader(Document document, ServiceScheduleReportResponse report) throws DocumentException {
        YearMonth month = YearMonth.parse(report.month());
        PdfPTable top = new PdfPTable(new float[]{3, 1});
        top.setWidthPercentage(100);
        PdfPCell title = borderless(new Phrase("Service Schedule Report - " +
                month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear(), TITLE));
        top.addCell(title);
        PdfPCell generated = borderless(new Phrase("Generated: " + LocalDate.now().format(DATE), SMALL));
        generated.setHorizontalAlignment(Element.ALIGN_RIGHT);
        top.addCell(generated);
        document.add(top);

        PdfPTable details = new PdfPTable(new float[]{1.35f, 2, 1.35f, 2.8f, 1.15f, 2});
        details.setWidthPercentage(100);
        details.setSpacingBefore(7);
        labelValue(details, "Technician Code", report.technicianCode());
        labelValue(details, "Technician Name", report.technicianName());
        labelValue(details, "Time Period", month.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + month.getYear());
        document.add(details);
        Paragraph heading = new Paragraph("SERVICE SCHEDULE SUMMARY", HEADING);
        heading.setAlignment(Element.ALIGN_CENTER);
        heading.setSpacingBefore(9);
        document.add(heading);
        Paragraph count = new Paragraph("Total Service Schedules: " + report.totalVisits(), BODY);
        count.setAlignment(Element.ALIGN_CENTER);
        count.setSpacingAfter(6);
        document.add(count);
    }

    private void addSummary(Document document, ServiceScheduleReportResponse report) throws DocumentException {
        Map<AgreementType, List<ServiceScheduleReportRow>> groups = new LinkedHashMap<>();
        for (ServiceScheduleReportRow row : report.visits()) groups.computeIfAbsent(row.serviceType(), ignored -> new ArrayList<>()).add(row);
        int number = 0;
        for (Map.Entry<AgreementType, List<ServiceScheduleReportRow>> group : groups.entrySet()) {
            Paragraph groupTitle = new Paragraph(group.getKey() + " - " + group.getValue().size() + " record(s)", HEADING);
            groupTitle.setSpacingBefore(5);
            groupTitle.setSpacingAfter(3);
            document.add(groupTitle);
            PdfPTable table = new PdfPTable(new float[]{.45f, 2.3f, 1f, 1.25f, 2.8f});
            table.setWidthPercentage(100);
            table.setHeaderRows(1);
            for (String heading : List.of("NO.", "Customer Name", "Q Number", "Serial Number", "Address")) {
                PdfPCell cell = new PdfPCell(new Phrase(heading, HEADING));
                cell.setBackgroundColor(new Color(235, 238, 241));
                cell.setPadding(4);
                table.addCell(cell);
            }
            for (ServiceScheduleReportRow row : group.getValue()) {
                addCell(table, String.valueOf(++number));
                addCell(table, text(row.customerName()));
                addCell(table, text(row.machineReferenceNumber()));
                addCell(table, text(row.serialNumber()));
                addCell(table, address(row));
            }
            document.add(table);
        }
    }

    private void addSlip(Document document, ServiceScheduleReportRow row, int number) throws DocumentException {
        PdfPTable slip = new PdfPTable(new float[]{1, 1});
        slip.setWidthPercentage(100);
        slip.setKeepTogether(true);
        slip.setSpacingAfter(5);
        PdfPCell left = new PdfPCell();
        left.setPadding(5);
        PdfPTable leftTable = new PdfPTable(new float[]{1.15f, 2.1f});
        leftTable.setWidthPercentage(100);
        slipField(leftTable, "No.", String.valueOf(number));
        slipField(leftTable, "Customer Code", text(row.customerCode()));
        slipField(leftTable, "Customer / Company Name", text(row.customerName()));
        slipField(leftTable, "Address", address(row));
        slipField(leftTable, "Telephone", text(row.telephone()));
        slipField(leftTable, "Machine Model", text(row.modelNumber()));
        slipField(leftTable, "Serial No.", text(row.serialNumber()));
        slipField(leftTable, "Q.No.", text(row.machineReferenceNumber()));
        LocalDate baseDate = row.agreementStartDate() != null ? row.agreementStartDate() : row.machineInstallDate();
        slipField(leftTable, "Machine Install / Agreement Date", date(baseDate));
        slipField(leftTable, "Maintenance Service Date", date(row.expectedVisitDate()));
        slipField(leftTable, "Visit No.", String.valueOf(row.visitNumber()));
        slipField(leftTable, "Service Type / Status", text(row.serviceType()));
        left.addElement(leftTable);
        slip.addCell(left);

        PdfPCell right = new PdfPCell();
        right.setPadding(5);
        PdfPTable rightTable = new PdfPTable(new float[]{1.1f, 2f});
        rightTable.setWidthPercentage(100);
        for (String label : List.of("Service Date", "Counter Reading", "Meter Reading", "Customer Name",
                "Customer Mobile No.", "Rubber Stamp", "Customer Signature", "Customer Designation")) {
            slipField(rightTable, label, "________________________________");
        }
        right.addElement(rightTable);
        slip.addCell(right);
        document.add(slip);
    }

    private void labelValue(PdfPTable table, String label, String value) {
        PdfPCell l = new PdfPCell(new Phrase(label, DETAIL_LABEL)); l.setPadding(4); table.addCell(l);
        PdfPCell v = new PdfPCell(new Phrase(text(value), BODY)); v.setPadding(4); table.addCell(v);
    }
    private void slipField(PdfPTable table, String label, String value) {
        PdfPCell l = borderless(new Phrase(label, HEADING)); l.setPadding(1.5f); table.addCell(l);
        PdfPCell v = borderless(new Phrase(text(value), SMALL)); v.setPadding(1.5f); table.addCell(v);
    }
    private void addCell(PdfPTable table, String value) { PdfPCell c = new PdfPCell(new Phrase(value, SMALL)); c.setPadding(3); table.addCell(c); }
    private PdfPCell borderless(Phrase phrase) { PdfPCell cell = new PdfPCell(phrase); cell.setBorder(Rectangle.NO_BORDER); return cell; }
    private String address(ServiceScheduleReportRow r) { return String.join(", ", java.util.stream.Stream.of(r.addressLine1(), r.addressLine2(), r.addressLine3()).filter(v -> v != null && !v.isBlank()).toList()); }
    private String date(LocalDate value) { return value == null ? "" : value.format(DATE); }
    private String text(Object value) { return value == null ? "" : value.toString(); }

    private static class Footer extends PdfPageEventHelper {
        @Override public void onEndPage(PdfWriter writer, Document document) {
            ColumnText.showTextAligned(writer.getDirectContent(), Element.ALIGN_CENTER,
                    new Phrase("Page " + writer.getPageNumber(), SMALL),
                    (document.right() + document.left()) / 2, document.bottom() - 14, 0);
        }
    }
}

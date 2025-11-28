package com.example.employeesalary.service;

import com.example.employeesalary.entity.Employee;
import com.example.employeesalary.entity.SalaryPayment;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Chunk;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

/**
 * Service responsible for generating PDF salary slips using OpenPDF.
 *
 * Layer: Service
 */
@Service
public class PdfService {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    /**
     * Generate a one-page salary slip PDF for the given employee and payment.
     *
     * @return PDF bytes
     */
    public byte[] generateSalarySlip(Employee employee, SalaryPayment payment) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, out);

            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Paragraph title = new Paragraph("Salary Slip", titleFont);
            title.setAlignment(Paragraph.ALIGN_CENTER);
            title.setSpacingAfter(20f);
            document.add(title);

            // Fonts for labels and values
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font valueFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

            // Employee info
            Paragraph p1 = new Paragraph();
            p1.add(new Chunk("Employee: ", labelFont));
            p1.add(new Chunk(employee.getFullName(), valueFont));
            document.add(p1);

            Paragraph p2 = new Paragraph();
            p2.add(new Chunk("Employee Code: ", labelFont));
            p2.add(new Chunk(employee.getEmployeeCode(), valueFont));
            document.add(p2);

            Paragraph p3 = new Paragraph();
            p3.add(new Chunk("Email: ", labelFont));
            p3.add(new Chunk(employee.getEmail(), valueFont));
            document.add(p3);

            Paragraph p4 = new Paragraph();
            p4.add(new Chunk("Month / Year: ", labelFont));
            p4.add(new Chunk(payment.getPayMonth() + " / " + payment.getPayYear(), valueFont));
            document.add(p4);

            Paragraph p5 = new Paragraph();
            p5.add(new Chunk("Payment Date: ", labelFont));
            p5.add(new Chunk(payment.getPaymentDate().format(DATE_FORMAT), valueFont));
            document.add(p5);

            document.add(new Paragraph(" ")); // empty line

            // Amounts table
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(60f);

            addAmountRow(table, "Gross Amount", payment.getGrossAmount(), labelFont, valueFont);
            addAmountRow(table, "Total Deductions", payment.getTotalDeductions(), labelFont, valueFont);
            addAmountRow(table, "Net Amount", payment.getNetAmount(), labelFont, valueFont);

            document.add(table);

            // Remarks, if any
            if (payment.getRemarks() != null && !payment.getRemarks().isBlank()) {
                Paragraph remarks = new Paragraph();
                remarks.setSpacingBefore(15f);
                remarks.add(new Chunk("Remarks: ", labelFont));
                remarks.add(new Chunk(payment.getRemarks(), valueFont));
                document.add(remarks);
            }

            document.close();
            return out.toByteArray();
        } catch (DocumentException e) {
            throw new IllegalStateException("Failed to generate salary slip PDF", e);
        }
    }

    private void addAmountRow(PdfPTable table,
                              String label,
                              BigDecimal amount,
                              Font labelFont,
                              Font valueFont) {

        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        PdfPCell valueCell = new PdfPCell(new Phrase(amount.toPlainString(), valueFont));

        table.addCell(labelCell);
        table.addCell(valueCell);
    }
}

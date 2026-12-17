package com.example.phonedoctorai.utils;

import android.content.Context;
import android.os.Environment;

import com.example.phonedoctorai.database.entity.DiagnosticReport;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PdfExportUtils {

    public static File exportReportToPdf(
            Context context,
            DiagnosticReport report
    ) throws Exception {

        String timeStamp = new SimpleDateFormat(
                "yyyyMMdd_HHmmss",
                Locale.getDefault()
        ).format(new Date());

        String fileName = "DiagnosticReport_" + timeStamp + ".pdf";

        File documentsDir = context.getExternalFilesDir(
                Environment.DIRECTORY_DOCUMENTS
        );

        if (documentsDir == null) {
            throw new Exception("Documents directory is unavailable.");
        }

        if (!documentsDir.exists() && !documentsDir.mkdirs()) {
            throw new Exception("Unable to create documents directory.");
        }

        File pdfFile = new File(documentsDir, fileName);

        PdfWriter writer = new PdfWriter(
                new FileOutputStream(pdfFile)
        );

        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        Paragraph header = new Paragraph(
                "PhoneDoctorAI - Clinical Diagnostic Report"
        )
                .setFontColor(ColorConstants.DARK_GRAY)
                .setFontSize(20)
                .setTextAlignment(TextAlignment.CENTER)
                .setBold();

        document.add(header);

        document.add(
                new Paragraph(
                        "Generated on: " +
                        new SimpleDateFormat(
                                "yyyy-MM-dd HH:mm:ss",
                                Locale.getDefault()
                        ).format(new Date(report.getTimestamp()))
                )
                        .setTextAlignment(TextAlignment.CENTER)
                        .setFontSize(10)
        );

        document.add(new Paragraph("\n"));

        Table table = new Table(
                UnitValue.createPercentArray(new float[]{1, 2})
        ).useAllAvailableWidth();

        table.addCell("Metric");
        table.addCell("Value");

        table.addCell("Health Score");
        table.addCell(
                report.getHealthScore() + "/100 (" +
                report.getHealthStatus() + ")"
        );

        table.addCell("Battery Health");
        table.addCell(
                report.getBatteryHealth() + "% (" +
                report.getBatteryStatus() + ")"
        );

        table.addCell("RAM Usage");
        table.addCell(
                DiagnosticUtils.formatSize(
                        report.getTotalRam() - report.getAvailableRam()
                ) + " / " +
                DiagnosticUtils.formatSize(report.getTotalRam())
        );

        table.addCell("Storage Usage");
        table.addCell(
                DiagnosticUtils.formatSize(
                        report.getTotalStorage() -
                        report.getAvailableStorage()
                ) + " / " +
                DiagnosticUtils.formatSize(report.getTotalStorage())
        );

        table.addCell("CPU Usage");
        table.addCell(
                String.format(
                        Locale.getDefault(),
                        "%.1f%%",
                        report.getCpuUsage()
                )
        );

        table.addCell("Thermal Status");
        table.addCell(String.valueOf(report.getThermalStatus()));

        document.add(table);

        if (report.getMlMetadata() != null) {
            document.add(
                    new Paragraph("\nAI Diagnostic Metadata:").setBold()
            );

            document.add(
                    new Paragraph(report.getMlMetadata()).setFontSize(8)
            );
        }

        if (report.getUserNotes() != null &&
                !report.getUserNotes().isEmpty()) {

            document.add(
                    new Paragraph("\nClinician Notes:").setBold()
            );

            document.add(new Paragraph(report.getUserNotes()));
        }

        document.close();

        return pdfFile;
    }
}

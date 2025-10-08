package com.example.myattendancesystem.service;

import com.example.myattendancesystem.model.AttendanceRecord;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Export service for generating Excel reports
 */
public class ExportService {

    /**
     * Export attendance records to Excel file
     * @param records the attendance records to export
     * @param filePath the output file path
     * @param title the report title
     * @return true if successful, false otherwise
     */
    public boolean exportAttendanceToExcel(List<AttendanceRecord> records, String filePath, String title) {
        if (records == null || records.isEmpty() || filePath == null || filePath.trim().isEmpty()) {
            return false;
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Attendance Report");

            // Create header style
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            CellStyle dateStyle = createDateStyle(workbook);

            // Create title row
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue(title != null ? title : "Attendance Report");
            titleCell.setCellStyle(headerStyle);

            // Merge cells for title
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 6));

            // Create header row
            Row headerRow = sheet.createRow(2);
            String[] headers = {"ID", "Student Name", "Teacher Name", "Date", "Session", "Status", "Remarks"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Fill data rows
            int rowNum = 3;
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            for (AttendanceRecord record : records) {
                Row row = sheet.createRow(rowNum++);
                
                // ID
                Cell idCell = row.createCell(0);
                idCell.setCellValue(record.getId());
                idCell.setCellStyle(dataStyle);
                
                // Student Name
                Cell studentCell = row.createCell(1);
                studentCell.setCellValue(record.getStudentName() != null ? record.getStudentName() : "");
                studentCell.setCellStyle(dataStyle);
                
                // Teacher Name
                Cell teacherCell = row.createCell(2);
                teacherCell.setCellValue(record.getTeacherName() != null ? record.getTeacherName() : "");
                teacherCell.setCellStyle(dataStyle);
                
                // Date
                Cell dateCell = row.createCell(3);
                dateCell.setCellValue(record.getDate().format(dateFormatter));
                dateCell.setCellStyle(dateStyle);
                
                // Session
                Cell sessionCell = row.createCell(4);
                sessionCell.setCellValue(record.getSession() != null ? record.getSession() : "");
                sessionCell.setCellStyle(dataStyle);
                
                // Status
                Cell statusCell = row.createCell(5);
                statusCell.setCellValue(record.getStatus().toString());
                statusCell.setCellStyle(dataStyle);
                
                // Remarks
                Cell remarksCell = row.createCell(6);
                remarksCell.setCellValue(record.getRemarks() != null ? record.getRemarks() : "");
                remarksCell.setCellStyle(dataStyle);
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write to file
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }

            return true;

        } catch (IOException e) {
            System.err.println("Error exporting to Excel: " + e.getMessage());
            return false;
        }
    }

    /**
     * Export student attendance summary to Excel
     * @param studentId the student ID
     * @param studentName the student name
     * @param records the attendance records
     * @param filePath the output file path
     * @return true if successful, false otherwise
     */
    public boolean exportStudentSummaryToExcel(int studentId, String studentName, 
                                             List<AttendanceRecord> records, String filePath) {
        if (records == null || filePath == null || filePath.trim().isEmpty()) {
            return false;
        }

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Student Attendance Summary");

            // Create styles
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            CellStyle summaryStyle = createSummaryStyle(workbook);

            // Title
            Row titleRow = sheet.createRow(0);
            Cell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("Student Attendance Summary - " + 
                                 (studentName != null ? studentName : "Student ID: " + studentId));
            titleCell.setCellStyle(headerStyle);
            sheet.addMergedRegion(new org.apache.poi.ss.util.CellRangeAddress(0, 0, 0, 6));

            // Summary statistics
            int totalRecords = records.size();
            long presentCount = records.stream()
                    .mapToLong(r -> r.getStatus() == AttendanceRecord.AttendanceStatus.PRESENT ? 1 : 0)
                    .sum();
            long absentCount = totalRecords - presentCount;
            double percentage = totalRecords > 0 ? (double) presentCount / totalRecords * 100.0 : 0.0;

            Row summaryRow1 = sheet.createRow(2);
            summaryRow1.createCell(0).setCellValue("Total Records:");
            summaryRow1.createCell(1).setCellValue(totalRecords);
            summaryRow1.getCell(0).setCellStyle(summaryStyle);
            summaryRow1.getCell(1).setCellStyle(summaryStyle);

            Row summaryRow2 = sheet.createRow(3);
            summaryRow2.createCell(0).setCellValue("Present:");
            summaryRow2.createCell(1).setCellValue(presentCount);
            summaryRow2.getCell(0).setCellStyle(summaryStyle);
            summaryRow2.getCell(1).setCellStyle(summaryStyle);

            Row summaryRow3 = sheet.createRow(4);
            summaryRow3.createCell(0).setCellValue("Absent:");
            summaryRow3.createCell(1).setCellValue(absentCount);
            summaryRow3.getCell(0).setCellStyle(summaryStyle);
            summaryRow3.getCell(1).setCellStyle(summaryStyle);

            Row summaryRow4 = sheet.createRow(5);
            summaryRow4.createCell(0).setCellValue("Attendance Percentage:");
            summaryRow4.createCell(1).setCellValue(String.format("%.2f%%", percentage));
            summaryRow4.getCell(0).setCellStyle(summaryStyle);
            summaryRow4.getCell(1).setCellStyle(summaryStyle);

            // Header row for detailed records
            Row headerRow = sheet.createRow(7);
            String[] headers = {"Date", "Session", "Status", "Remarks"};
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            // Fill detailed records
            int rowNum = 8;
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            
            for (AttendanceRecord record : records) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(record.getDate().format(dateFormatter));
                row.createCell(1).setCellValue(record.getSession() != null ? record.getSession() : "");
                row.createCell(2).setCellValue(record.getStatus().toString());
                row.createCell(3).setCellValue(record.getRemarks() != null ? record.getRemarks() : "");
                
                for (int i = 0; i < 4; i++) {
                    row.getCell(i).setCellStyle(dataStyle);
                }
            }

            // Auto-size columns
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write to file
            try (FileOutputStream fileOut = new FileOutputStream(filePath)) {
                workbook.write(fileOut);
            }

            return true;

        } catch (IOException e) {
            System.err.println("Error exporting student summary to Excel: " + e.getMessage());
            return false;
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        return style;
    }

    private CellStyle createDateStyle(Workbook workbook) {
        CellStyle style = createDataStyle(workbook);
        DataFormat dataFormat = workbook.createDataFormat();
        style.setDataFormat(dataFormat.getFormat("yyyy-mm-dd"));
        return style;
    }

    private CellStyle createSummaryStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }
}

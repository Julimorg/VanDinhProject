package com.example.common.service;

import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Xuat 1 danh sach du lieu (list of rows, moi row la 1 list gia tri theo dung thu tu header)
 * ra file .xlsx - dung chung cho moi module (Category/Supplier/Product/...), tranh lap code
 * POI o tung noi. Khac voi ExcelImportService (doc file nguoi dung upload len), day la chieu
 * nguoc lai: lay du lieu dang co trong DB ghi ra file cho admin tai ve.
 */
@Service
public class ExcelExportService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public byte[] exportToExcel(String sheetName, List<String> headers, List<List<Object>> rows) {
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers.get(i));
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(i, 25 * 256);
            }

            CellStyle wholeNumberStyle = workbook.createCellStyle();
            wholeNumberStyle.setDataFormat(workbook.createDataFormat().getFormat("0"));
            CellStyle decimalNumberStyle = workbook.createCellStyle();
            decimalNumberStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0.##"));

            int rowIdx = 1;
            for (List<Object> rowData : rows) {
                Row row = sheet.createRow(rowIdx++);
                for (int i = 0; i < rowData.size(); i++) {
                    writeCell(row.createCell(i), rowData.get(i), wholeNumberStyle, decimalNumberStyle);
                }
            }

            sheet.createFreezePane(0, 1);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new AppException(ErrorCode.EXPORT_EXCEL_FILE_FAILED);
        }
    }

    private void writeCell(Cell cell, Object value, CellStyle wholeNumberStyle, CellStyle decimalNumberStyle) {
        if (value == null) {
            cell.setBlank();
        } else if (value instanceof Number number) {
            double doubleValue = number.doubleValue();
            cell.setCellValue(doubleValue);
            cell.setCellStyle(doubleValue == Math.floor(doubleValue) ? wholeNumberStyle : decimalNumberStyle);
        } else if (value instanceof Boolean bool) {
            cell.setCellValue(bool);
        } else if (value instanceof LocalDateTime dateTime) {
            cell.setCellValue(dateTime.format(DATE_FORMAT));
        } else if (value instanceof BigDecimal decimal) {
            cell.setCellValue(decimal.doubleValue());
        } else {
            cell.setCellValue(value.toString());
        }
    }
}

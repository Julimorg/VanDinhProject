package com.example.service;

import org.springframework.security.access.prepost.PreAuthorize;
import com.example.common.dto.ImportExcelFile.Request.ImportColumnReq;
import com.example.common.dto.ImportExcelFile.Response.ImportSaveResult;
import com.example.common.dto.category.request.CategoryExcelRow;
import com.example.common.dto.category.request.CreateCategoryReq;
import com.example.common.interfaces.importExcel.ImportableExcel;
import com.example.persistence.enumTable.ProducType;
import com.example.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
public class CategoryImportService implements ImportableExcel<CategoryExcelRow> {

    private final CategoryService categoryService;
    private final CategoryRepository categoryRepository;

    private static final List<String> TYPE_OPTIONS = Arrays.stream(ProducType.values()).map(Enum::name).toList();

    @Override
    public List<ImportColumnReq> getColumns() {
        return List.of(
                ImportColumnReq.builder().field("categoryName").header("Tên danh mục").required(true)
                        .note("Tên duy nhất, không được trùng danh mục đã có").sample("Sơn phủ ngoại thất").build(),
                ImportColumnReq.builder().field("type").header("Loại danh mục").required(true)
                        .note("PAINT = sơn (có màu/bề mặt), TOOL = dụng cụ, CHEMICAL = hóa chất/bột trét/dung môi, " +
                                "OTHER = loại khác. Không đổi được sau khi danh mục đã có sản phẩm")
                        .options(TYPE_OPTIONS).sample("PAINT").build(),
                ImportColumnReq.builder().field("categoryDescription").header("Mô tả").required(false)
                        .sample("Sơn nước dùng cho tường ngoài trời").build()
        );
    }

    @Override
    public CategoryExcelRow mapRow(Map<String, String> rawRow, int rowNumber) {
        return CategoryExcelRow.builder()
                .categoryName(rawRow.get("Tên danh mục"))
                .type(parseType(rawRow.get("Loại danh mục")))
                .categoryDescription(rawRow.get("Mô tả"))
                .build();
    }

    private ProducType parseType(String value) {
        if (!StringUtils.hasText(value)) return null;
        try {
            return ProducType.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public List<String> validateRow(CategoryExcelRow row, int rowNumber) {
        List<String> errors = new ArrayList<>();

        if (!StringUtils.hasText(row.getCategoryName())) errors.add("Tên danh mục không được trống");
        else if (categoryRepository.existsByCategoryName(row.getCategoryName()))
            errors.add("Danh mục '" + row.getCategoryName() + "' đã tồn tại");

        if (row.getType() == null) errors.add("Loại danh mục không hợp lệ, phải là một trong: " + TYPE_OPTIONS);

        return errors;
    }

    @Override
    public ImportSaveResult saveAll(List<CategoryExcelRow> validData) {
        Set<String> namesInFile = new HashSet<>();
        for (CategoryExcelRow row : validData) {
            if (!namesInFile.add(row.getCategoryName().trim().toLowerCase())) {
                throw new RuntimeException("Tên danh mục bị trùng trong file: " + row.getCategoryName());
            }
            categoryService.createCategory(CreateCategoryReq.builder()
                    .categoryName(row.getCategoryName())
                    .categoryDescription(row.getCategoryDescription())
                    .type(row.getType())
                    .build());
        }
        return ImportSaveResult.allInserted(validData.size());
    }

    @Override
    public void addReferenceSheets(XSSFWorkbook workbook) {
        Sheet sheet = workbook.createSheet("Danh mục đã có");
        CellStyle headerStyle = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(font);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Tên danh mục");
        header.createCell(1).setCellValue("Loại");
        header.getCell(0).setCellStyle(headerStyle);
        header.getCell(1).setCellStyle(headerStyle);

        int rowIdx = 1;
        for (var category : categoryRepository.findAll().stream()
                .sorted((a, b) -> a.getCategoryName().compareToIgnoreCase(b.getCategoryName())).toList()) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(category.getCategoryName());
            row.createCell(1).setCellValue(category.getType() != null ? category.getType().name() : "");
        }
        sheet.setColumnWidth(0, 35 * 256);
        sheet.setColumnWidth(1, 20 * 256);
    }
}

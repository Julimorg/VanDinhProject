package com.example.service;

import com.example.common.dto.category.request.CreateCategoryReq;
import com.example.common.dto.category.request.UpdateCategoryReq;
import com.example.common.dto.category.response.*;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.category.CategoryPublicService;
import com.example.common.interfaces.product.ProductInternalService;
import com.example.common.service.ExcelExportService;
import com.example.common.service.FileUploadService;
import com.example.config.CategorySpecification;
import com.example.mapper.CategoryMapper;
import com.example.persistence.entity.Category;
import com.example.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.context.ApplicationEventPublisher;
import java.util.ArrayList;
import java.util.List;
import com.example.common.events.search.SearchIndexEvent;
import com.example.common.events.search.SearchDeleteEvent;

@Service
@Slf4j
@RequiredArgsConstructor
public class CategoryService implements CategoryPublicService {

    private final CategoryRepository categoryRepository;

    private final CategoryMapper categoryMapper;

    private final FileUploadService fileUploadService;

    private final ExcelExportService excelExportService;

    private final ApplicationEventPublisher publisher;

    private final ProductInternalService productInternalService;

    @Override
    public List<GetCategoriesSelectionRes> getCategoriesSelection(){
        return categoryRepository
                .findAll()
                .stream()
                .map(categoryMapper::toGetCategoriesSelectionRes).toList();
    }

    @Override
    public Page<GetCategoriesRes> getCategories(Pageable pageable, String keyword){
        Specification<Category> specification = CategorySpecification
                .from(CategorySpecification
                        .CategoryFilter
                        .keywordOnly(keyword)
        );
        return categoryRepository.findAll(specification, pageable)
                .map(categoryMapper::toGetCategoriesRes);
    }

    @Override
    public GetDetailCategoryRes getCategory(String id){
        Category category = categoryRepository
                .findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        return categoryMapper.toGetDetailCategoryRes(category);
    }

    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public CreateCategoryRes createCategory(CreateCategoryReq request){

        if(categoryRepository.existsByCategoryName(request.getCategoryName())){
            throw new AppException(ErrorCode.CATEGORY_EXISTED);
        }

        Category category = categoryMapper.toCategory(request);

        category.setCategoryImage(fileUploadService
                .uploadImageIfPresent(
                        request.getCategoryImage(),
                        request.getCategoryName())
        );

        category = categoryRepository.save(category);

        //  TODO
        //  CONFIG ELASTICSEARCH !
        //  elasticSearchService.saveCategory(category);
        publisher.publishEvent(SearchIndexEvent.builder()
                .id("C_" + category.getCategoryId())
                .type("CATEGORY")
                .entityId(category.getCategoryId())
                .name(category.getCategoryName())
                .image(category.getCategoryImage())
                .build());

        return categoryMapper.toCreateCategoryRes(category);
    }


    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public UpdateCategoryRes updateCategory(String id, UpdateCategoryReq request){

        Category category = categoryRepository
                .findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.CATEGORY_NOT_FOUND));

        // Doi type cua 1 category dang co product se lam productType cua cac product do lech
        // voi detail-table that su cua chung - tu choi, giong nhu quy tac doi category cho product.
        if (request.getType() != null && request.getType() != category.getType()
                && productInternalService.existsByCategoryId(id)) {
            throw new AppException(ErrorCode.CATEGORY_HAS_PRODUCTS);
        }

        // uploadImageIfPresent tra ve null khi khong co file moi - chi ghi de anh khi thuc su
        // co anh moi, tranh xoa mat anh cu luc sua cac field khac ma khong kem anh.
        String newCategoryImage = fileUploadService
                .uploadImageIfPresent(
                        request.getCategoryImage(),
                        request.getCategoryName());
        if (newCategoryImage != null) {
            category.setCategoryImage(newCategoryImage);
        }

        categoryMapper.updateCategory(category, request);

        category = categoryRepository.save(category);
        //  TODO
        //  CONFIG ELASTICSEARCH !
        //  elasticSearchService.saveCategory(category);
        publisher.publishEvent(SearchIndexEvent.builder()
                .id("C_" + category.getCategoryId())
                .type("CATEGORY")
                .entityId(category.getCategoryId())
                .name(category.getCategoryName())
                .image(category.getCategoryImage())
                .build());

        return categoryMapper.toUpdateCategoryRes(category);
    }

    public byte[] exportCategoriesToExcel() {
        List<Category> categories = categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "categoryName"));

        List<String> headers = List.of("ID", "Tên danh mục", "Loại", "Mô tả", "Ngày tạo", "Ngày cập nhật");
        List<List<Object>> rows = new ArrayList<>();
        for (Category category : categories) {
            rows.add(List.of(
                    nullSafe(category.getCategoryId()),
                    nullSafe(category.getCategoryName()),
                    category.getType() != null ? category.getType().name() : "",
                    nullSafe(category.getCategoryDescription()),
                    category.getCreateAt() != null ? category.getCreateAt() : "",
                    category.getUpdateAt() != null ? category.getUpdateAt() : ""
            ));
        }

        return excelExportService.exportToExcel("Danh mục", headers, rows);
    }

    private String nullSafe(String value) {
        return value != null ? value : "";
    }

    @Override
    @PreAuthorize("hasAnyRole('ROLE_ADMIN','ROLE_STAFF')")
    public void deleteCategory(String id){
        //  TODO
        //  CONFIG ELASTICSEARCH !
        //  elasticSearchService.delete("C_"+id);

        // Tu choi xoa neu con Product dang tham chieu category nay, tranh mat du lieu do cascade delete.
        if (productInternalService.existsByCategoryId(id)) {
            throw new AppException(ErrorCode.CATEGORY_HAS_PRODUCTS);
        }

        categoryRepository.deleteById(id);
        publisher.publishEvent(new SearchDeleteEvent("C_" + id));
    }

}

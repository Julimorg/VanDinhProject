package com.example.service;

import com.example.common.dto.product.request.UpdateProductReq;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.category.CategoryInternalService;
import com.example.common.interfaces.supplier.SupplierInternalService;
import com.example.common.service.FileUploadService;
import com.example.persistence.entity.Category;
import com.example.persistence.entity.Product;
import com.example.persistence.entity.Supplier;
import com.example.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductHelpClassService {

    private final CategoryInternalService categoryInternalService;

    private final SupplierInternalService supplierInternalService;

    private final ProductRepository productRepository;

    private final FileUploadService fileUploadService;


    public List<String> uploadImages(UpdateProductReq request){

        List<String> urls = new ArrayList<>();

        if (request.getProductImage() == null || request.getProductImage().length == 0) {
            return urls;
        }
        for (MultipartFile file : request.getProductImage()) {
            String url = fileUploadService
                    .uploadImageIfPresent(file, request.getProductName());
            if (url != null) urls.add(url);
        }
        return urls;
    }

    /** Dung khi TAO product moi: productType luon duoc server derive tu category.getType(),
     * khong cho client tu chon - tranh bug productType lech voi detail-table that su. */
    public void checkSupplierCategoryAndSetThemIntoProduct(Product product,
                                                           String supplierId,
                                                           String categoryId){
        Supplier supplier = supplierId != null ? supplierInternalService.getSupplierById(supplierId) : null;
        Category category = categoryId != null ? categoryInternalService.getCategory(categoryId) : null;
        checkSupplierCategoryAndSetThemIntoProduct(product, supplier, category);
    }

    /** Ban entity-truc-tiep cua ham tren - dung khi caller (vd import Excel hang loat) da san co
     * Supplier/Category trong cache cua rieng no, tranh phai fetch lai tung dong tu DB. */
    public void checkSupplierCategoryAndSetThemIntoProduct(Product product,
                                                           Supplier supplier,
                                                           Category category){
        if (supplier != null){
            product.setSupplier(supplier);
        }

        if (category != null){
            product.setCategory(category);
            product.setProductType(category.getType());
        }
    }

    /** Dung khi UPDATE product: cho phep doi supplier tu do, nhung tu choi doi category sang
     * mot category co type khac productType hien tai cua product (tranh lam lech detail-table
     * dang gan voi cac variant hien co). Muon doi hang hoan toan sang loai khac thi phai tao
     * product moi. */
    public void checkSupplierCategoryAndSetThemIntoProductForUpdate(Product product,
                                                                     String supplierId,
                                                                     String categoryId){

        Supplier supplier = supplierId != null ? supplierInternalService.getSupplierById(supplierId) : null;
        Category category = categoryId != null ? categoryInternalService.getCategory(categoryId) : null;
        checkSupplierCategoryAndSetThemIntoProductForUpdate(product, supplier, category);
    }

    /** Ban entity-truc-tiep cua ham tren - dung khi caller (vd import Excel hang loat) da san co
     * Supplier/Category trong cache cua rieng no, tranh phai fetch lai tung dong tu DB. */
    public void checkSupplierCategoryAndSetThemIntoProductForUpdate(Product product,
                                                                     Supplier supplier,
                                                                     Category category){
        if (supplier != null){
            product.setSupplier(supplier);
        }

        if (category != null){
            if (category.getType() != product.getProductType()) {
                throw new AppException(ErrorCode.CATEGORY_TYPE_MISMATCH);
            }
            product.setCategory(category);
        }
    }

}

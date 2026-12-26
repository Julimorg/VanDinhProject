package com.example.service;
import com.example.common.dto.wishlist.response.AddWishListRes;
import com.example.common.dto.wishlist.response.GetWishList;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.product.ProductInternalService;
import com.example.common.interfaces.user.UserInternalService;
import com.example.mapper.WishListMapper;
import com.example.persistence.entity.ProductVariant;
import com.example.persistence.entity.User;
import com.example.persistence.entity.WishList;
import com.example.repository.WishListRepository;
import com.example.security.Util.UtilSecurityClass;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_STAFF', 'ROLE_ADMIN')")
public class WishListService {

    private final WishListRepository wishListRepository;

    private final WishListMapper wishListMapper;

    private final UserInternalService userInternalService;

    private final ProductInternalService productInternalService;

    private final UtilSecurityClass utilSecurityClass;

    public boolean isInWishlist(String userId, String variantId) {
        utilSecurityClass.requireOwner(userId);
        return wishListRepository.existsByUserIdAndVariantVariantId(userId, variantId);
    }

    public AddWishListRes addProductToWishList(String userId, String variantId) {

        utilSecurityClass.requireOwner(userId);

        if ( wishListRepository.existsByUserIdAndVariantVariantId(userId, variantId) ) {
            throw new AppException(ErrorCode.PRODUCT_EXISTED_IN_WISHLIST);
        }

        User user = userInternalService.getUserById(userId);

        ProductVariant variant = productInternalService.getVariantById(variantId);

        WishList wishList = WishList.builder()
                .user(user)
                .variant(variant)
                .createAt(LocalDateTime.now())
                .build();

        WishList saved = wishListRepository.save(wishList);

        return wishListMapper.toAddWishListRes(saved);
    }

    @Transactional
    public void removeFromWishlist(String userId, String variantId) {
        utilSecurityClass.requireOwner(userId);
        if (!wishListRepository.existsByUserIdAndVariantVariantId(userId, variantId)) {
            throw new AppException(ErrorCode.PRODUCT_NONE_EXISTED_IN_WISHLIST);
        }
        wishListRepository.deleteByUserIdAndVariantVariantId(userId, variantId);
    }


    @Transactional
    public String toggleWishlist(String userId, String variantId) {
        utilSecurityClass.requireOwner(userId);
        if (wishListRepository.existsByUserIdAndVariantVariantId(userId, variantId)) {
            wishListRepository.deleteByUserIdAndVariantVariantId(userId, variantId);
            return "Đã xóa khỏi wishlist";
        } else {
            addProductToWishList(userId, variantId);
            return "Đã thêm vào wishlist";
        }
    }


    public Page<GetWishList> getWishListUser(String userId, Pageable pageable){

         utilSecurityClass.requireOwner(userId);
         userInternalService.validateUserExists(userId);


        return wishListRepository
                .findByUserId(userId, pageable)
                .map(wishList -> wishListMapper
                        .toWishlistResponse(wishList));
    }

    // TODO
    // MAKING A TRACKING FAVOR PRODUCT FOR USER
}

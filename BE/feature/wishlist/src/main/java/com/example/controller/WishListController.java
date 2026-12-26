package com.example.controller;
import com.example.common.dto.wishlist.response.AddWishListRes;
import com.example.common.dto.wishlist.response.GetWishList;
import com.example.common.response.ApiResponse;
import com.example.service.WishListService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("api/v1/wishlist")
@RequiredArgsConstructor
public class WishListController {

    private final WishListService wishListService;

    @GetMapping("/{userId}")
    public ApiResponse<Page<GetWishList>> getWishlist(
            @PageableDefault(size = 10, sort = "createAt", direction = Sort.Direction.ASC) Pageable pageable,
            @PathVariable String userId) {
        return ApiResponse.<Page<GetWishList>>builder()
                .status_code(HttpStatus.OK.value())
                .message(HttpStatus.OK.getReasonPhrase())
                .data(wishListService.getWishListUser(userId, pageable))
                .timestamp(LocalDateTime.now())
                .build();
    }

    @GetMapping("/{userId}/check/{variantId}")
    public ApiResponse<Boolean> isWishList(
            @PathVariable String userId,
            @PathVariable String variantId) {
        return ApiResponse.<Boolean>builder()
                .status_code(HttpStatus.OK.value())
                .message(HttpStatus.OK.getReasonPhrase())
                .data(wishListService.isInWishlist(userId, variantId))
                .timestamp(LocalDateTime.now())
                .build();
    }

    @PostMapping("/{userId}/{variantId}")
    public ApiResponse<AddWishListRes>addWishList(
            @PathVariable String userId,
            @PathVariable String variantId) {
        return ApiResponse.<AddWishListRes>builder()
                .status_code(HttpStatus.OK.value())
                .message(HttpStatus.OK.getReasonPhrase())
                .data(wishListService.addProductToWishList(userId, variantId))
                .timestamp(LocalDateTime.now())
                .build();
    }

    @DeleteMapping("/{userId}/{variantId}")
    public ApiResponse<String> removeWishList(
            @PathVariable String userId,
            @PathVariable String variantId) {
        wishListService.removeFromWishlist(userId, variantId);
        return ApiResponse.<String>builder()
                .status_code(HttpStatus.OK.value())
                .message(HttpStatus.OK.getReasonPhrase())
                .data("Removed from wishlist")
                .timestamp(LocalDateTime.now())
                .build();
    }

    @PutMapping("/{userId}/{variantId}/toggle")
    public ApiResponse<String> toggleWishList(
            @PathVariable String userId,
            @PathVariable String variantId) {
        return ApiResponse.<String>builder()
                .status_code(HttpStatus.OK.value())
                .message(HttpStatus.OK.getReasonPhrase())
                .data(wishListService.toggleWishlist(userId, variantId))
                .timestamp(LocalDateTime.now())
                .build();
    }


}

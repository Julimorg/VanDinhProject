package com.example.service;

import com.example.common.interfaces.wishlist.WishlistInternalService;
import com.example.repository.WishListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WishListInternalServiceImp implements WishlistInternalService {

    private final WishListRepository wishListRepository;

    @Override
    public boolean existsByVariantId(String variantId) {
        return wishListRepository.countByVariantId(variantId) > 0;
    }
}

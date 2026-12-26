package com.example.service;

import com.example.common.dto.cart.request.AddItemToCartReq;
import com.example.common.dto.cart.request.UpdateCartItemQuantityReq;
import com.example.common.dto.cart.response.CartItemDetailRes;
import com.example.common.dto.cart.response.GetCartRes;
import com.example.common.enums.ErrorCode;
import com.example.common.exception.AppException;
import com.example.common.interfaces.product.ProductInternalService;
import com.example.common.interfaces.user.UserInternalService;
import com.example.mapper.CartMapper;
import com.example.persistence.entity.Cart;
import com.example.persistence.entity.CartItem;
import com.example.persistence.entity.ProductVariant;
import com.example.persistence.entity.User;
import com.example.repository.CartItemRepository;
import com.example.repository.CartRepository;
import com.example.security.Util.UtilSecurityClass;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ROLE_USER', 'ROLE_STAFF', 'ROLE_ADMIN')")
public class CartService {

    private final CartRepository cartRepository;

    private final CartItemRepository cartItemRepository;

    private final CartMapper cartMapper;

    private final UserInternalService userInternalService;

    private final ProductInternalService productInternalService;

    private final UtilSecurityClass utilSecurityClass;

    @Transactional
    public GetCartRes getCart(String userId) {
        utilSecurityClass.requireOwner(userId);
        Cart cart = findOrCreateCart(userId);
        return cartMapper.toGetCartRes(cart);
    }

    private void validateQuantity(int quantity, ProductVariant variant) {
        if (quantity < 0 || quantity > variant.getQuantity()) {
            throw new AppException(ErrorCode.INSUFFICIENT_STOCK);
        }
    }

    private void requireCartItemOwner(CartItem cartItem) {
        utilSecurityClass.requireOwner(cartItem.getCart().getUser().getId());
    }

    private void reCalculateCart(Cart cart) {
        cart.setTotalQuantity(
                cart.getCartItems()
                        .stream()
                        .mapToInt(CartItem::getQuantity)
                        .sum()
        );
        cart.setTotalPrice(
                cart.getCartItems().stream()
                        .map(item -> item.getVariant().getPrice()
                                .multiply(BigDecimal.valueOf(item.getQuantity())))
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        );
        cart.setUpdateAt(LocalDateTime.now());
    }

    private Cart findOrCreateCart(String userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {

            User user = userInternalService.getUserById(userId);

            Cart newCart = Cart.builder()
                    .user(user)
                    .totalQuantity(0)
                    .totalPrice(BigDecimal.ZERO)
                    .cartItems(new ArrayList<>())
                    .createAt(LocalDateTime.now())
                    .updateAt(LocalDateTime.now())
                    .build();
            user.setCart(newCart);
            log.info("Created new cart for userId={}", userId);
            return cartRepository.save(newCart);
        });
    }


    @Transactional
    public GetCartRes addProductToCart(String userId,
                                       AddItemToCartReq request) {

        utilSecurityClass.requireOwner(userId);

        Cart cart = findOrCreateCart(userId);

        ProductVariant variant = productInternalService
                .getVariantById(request.getVariantId());

        validateQuantity(request.getQuantity(), variant);

        Optional<CartItem> existingItem = cart
                .getCartItems()
                .stream()
                .filter(ci -> ci.getVariant()
                        .getVariantId()
                        .equals(request.getVariantId()))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem cartItem = existingItem.get();

            validateQuantity(cartItem.getQuantity() + request.getQuantity(), variant);
            cartItem.setQuantity(cartItem.getQuantity() + request.getQuantity());
            cartItem.setUpdateAt(LocalDateTime.now());
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .variant(variant)
                    .quantity(request.getQuantity())
                    .createAt(LocalDateTime.now())
                    .updateAt(LocalDateTime.now())
                    .build();
            cart.getCartItems().add(newItem);
        }

        reCalculateCart(cart);

        return cartMapper
                .toGetCartRes(cartRepository.save(cart));
    }

    @Transactional
    public CartItemDetailRes updateCartItem(String cartItemId,
                                            UpdateCartItemQuantityReq request) {

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_ITEM_NOT_FOUND));

        requireCartItemOwner(cartItem);

        validateQuantity(request.getQuantity(), cartItem.getVariant());

        cartItem.setQuantity(request.getQuantity());
        cartItem.setUpdateAt(LocalDateTime.now());

        reCalculateCart(cartItem.getCart());
        cartRepository.save(cartItem.getCart());

        return cartMapper.toCartItemDetailRes(cartItem);
    }

    @Transactional
    public void deleteCartItem(String cartItemId) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new AppException(ErrorCode.CART_ITEM_NOT_FOUND));

        requireCartItemOwner(cartItem);

        Cart cart = cartItem.getCart();
        cart.getCartItems().remove(cartItem);
        cartItemRepository.delete(cartItem);

        reCalculateCart(cart);
        cartRepository.save(cart);
    }






}

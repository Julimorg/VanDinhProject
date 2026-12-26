package com.example.mapper;
import com.example.common.dto.cart.response.CartItemDetailRes;
import com.example.common.dto.cart.response.GetCartRes;
import com.example.common.dto.product.response.ProductForCartItem;
import com.example.persistence.entity.Cart;
import com.example.persistence.entity.CartItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {

    Cart toGetCartByIdWithInterface( Cart cart);

    @Mapping(source = "createAt",     target = "createdAt")
    @Mapping(source = "updateAt",     target = "updatedAt")
    @Mapping(source = "cartItems",    target = "items")
    GetCartRes toGetCartRes(Cart cart);

    @Mapping(source = "cart.cartId",  target = "cartId")
    @Mapping(source = "cartItem",     target = "product")
    CartItemDetailRes toCartItemDetailRes(CartItem cartItem);


    @Mapping(source = "variant.product.productId",       target = "productId")
    @Mapping(source = "variant.variantId",                target = "variantId")
    @Mapping(source = "variant.product.productName",     target = "productName")
    @Mapping(source = "variant.product.productImage",    target = "productImage")
    @Mapping(source = "variant.variantLabel",             target = "variantLabel")
    @Mapping(source = "variant.packSpec",                 target = "packSpec")
    @Mapping(source = "variant.unit",                     target = "unit")
    @Mapping(source = "variant.sku",                      target = "sku")
    @Mapping(source = "quantity",                         target = "productQuantity")
    @Mapping(source = "variant.discount",                 target = "discount")
    @Mapping(source = "variant.price",                    target = "productPrice")
    @Mapping(source = "variant.product.category.categoryName", target = "categoryName")
    ProductForCartItem toProductForCartItem(CartItem cartItem);


}

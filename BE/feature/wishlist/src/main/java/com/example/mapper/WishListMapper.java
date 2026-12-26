package com.example.mapper;
import com.example.common.dto.wishlist.response.AddWishListRes;
import com.example.common.dto.wishlist.response.GetWishList;
import com.example.persistence.entity.WishList;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WishListMapper {

    @Mapping(source = "wishListId", target = "wishListId")
    @Mapping(source = "variant.product.productId", target = "productId")
    @Mapping(source = "variant.variantId", target = "variantId")
    @Mapping(source = "variant.product.productName", target = "productName")
    @Mapping(source = "variant.product.productDescription", target = "productDescription")
    @Mapping(source = "variant.price", target = "productPrice")
    @Mapping(source = "variant.discount", target = "discount")
    @Mapping(source = "variant.product.productImage", target = "productImage")
    @Mapping(source = "variant.variantLabel", target = "variantLabel")
    @Mapping(source = "variant.packSpec", target = "packSpec")
    @Mapping(source = "variant.unit", target = "unit")
    @Mapping(source = "variant.quantity", target = "productQuantity")
    @Mapping(source = "createAt", target = "createAt")
    GetWishList toWishlistResponse(WishList wishlist);

    @Mapping(source = "wishListId", target = "wishListId")
    @Mapping(source = "variant.product.productId", target = "productId")
    @Mapping(source = "variant.variantId", target = "variantId")
    @Mapping(source = "variant.product.productName", target = "productName")
    @Mapping(source = "variant.product.productDescription", target = "productDescription")
    @Mapping(source = "variant.price", target = "productPrice")
    @Mapping(source = "variant.discount", target = "discount")
    @Mapping(source = "variant.product.productImage", target = "productImage")
    @Mapping(source = "variant.variantLabel", target = "variantLabel")
    @Mapping(source = "variant.packSpec", target = "packSpec")
    @Mapping(source = "variant.unit", target = "unit")
    @Mapping(source = "variant.quantity", target = "productQuantity")
    @Mapping(source = "createAt", target = "createAt")
    AddWishListRes toAddWishListRes(WishList wishList);
}

package com.example.user.domain.mapper;



import com.example.common.dto.user.request.CreateUserReq;
import com.example.common.dto.user.request.UpdateMyProfileReq;
import com.example.common.dto.user.request.UpdateUserByAdminReq;
import com.example.common.dto.user.response.*;
import com.example.persistence.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    //* =========================== GET MAPPER ===========================

    // orderCount/totalSpent/wishlistCount duoc tinh rieng theo batch o UserService
    // (query gom theo userId, tranh N+1) - khong tinh duoc tu 1 User don le trong mapper.
    @Mapping(target = "orderCount", ignore = true)
    @Mapping(target = "totalSpent", ignore = true)
    @Mapping(target = "wishlistCount", ignore = true)
    GetUserRes toGetUser(User user);

    GetUserProfileDetailByAdminRes toGetUserProfileDetailByAdminRes(User user);

    GetUserSelectionRes toGetUserSelection(User user);

    GetMyProfileDetailRes toGetProfileDetailRes(User user);

    User toGetUserByIdWithInterface(User user);

    //* =========================== POST MAPPER ===========================

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userImg", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    @Mapping(target = "forgotPassword", ignore = true)
    User toCreateUser(CreateUserReq request);

    CreateUserRes toCreateUserRes(User user);

    //* =========================== UPDATE MAPPER ===========================

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userImg", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    @Mapping(target = "forgotPassword", ignore = true)
    void toUpdateMyProfile(@MappingTarget User user, UpdateMyProfileReq request);

    UpdateMyProfileRes toUpdateMyProfileRes(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userImg", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "updateAt", ignore = true)
    @Mapping(target = "forgotPassword", ignore = true)
    void toUpdateUserByAdmin(@MappingTarget User user, UpdateUserByAdminReq request);

    UpdateUserByAdminRes toUpdateUseByAdminRes(User user);

}

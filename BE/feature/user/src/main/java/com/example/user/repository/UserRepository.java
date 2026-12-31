package com.example.user.repository;


import com.example.persistence.entity.User;
import com.example.user.repository.projection.UserOrderStatsProjection;
import com.example.user.repository.projection.UserWishlistStatsProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String>, JpaSpecificationExecutor<User> {

    Optional<User> findByUserName(String userName);

    Boolean existsByUserName(String username);

    Boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    List<User> findDistinctByRoles_NameIn(List<String> roles);

    //* Gom theo userId trong 1 query (tranh N+1) de GetUserRes co the hien orderCount/totalSpent
    //* - chi tinh tien cac don Approved, khong tinh Pending/Canceled vao totalSpent.
    @Query("SELECT o.user.id AS userId, COUNT(o) AS orderCount, " +
            "COALESCE(SUM(CASE WHEN o.orderStatus = com.example.persistence.enumTable.OrderStatus.Approved " +
            "THEN o.orderAmount ELSE 0 END), 0) AS totalSpent " +
            "FROM Order o WHERE o.user.id IN :userIds GROUP BY o.user.id")
    List<UserOrderStatsProjection> findOrderStatsByUserIds(@Param("userIds") Collection<String> userIds);

    @Query("SELECT w.user.id AS userId, COUNT(w) AS wishlistCount " +
            "FROM WishList w WHERE w.user.id IN :userIds GROUP BY w.user.id")
    List<UserWishlistStatsProjection> findWishlistCountsByUserIds(@Param("userIds") Collection<String> userIds);

}

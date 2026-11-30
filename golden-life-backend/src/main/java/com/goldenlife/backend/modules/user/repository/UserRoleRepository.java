package com.goldenlife.backend.modules.user.repository;

import com.goldenlife.backend.modules.user.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {

    List<UserRole> findByUser_UserId(Long userId);

    @Query("SELECT ur FROM UserRole ur JOIN FETCH ur.role r WHERE ur.user.userId = :userId AND r.active = true")
    List<UserRole> findActiveRolesByUserId(@Param("userId") Long userId);

    boolean existsByUser_UserIdAndRole_RoleId(Long userId, Long roleId);

    @Query("SELECT COUNT(DISTINCT ur.user.userId) FROM UserRole ur WHERE ur.role.roleName = :roleName AND ur.user.accountStatus = 'ACTIVE' AND ur.role.active = true")
    long countActiveUsersWithRole(@Param("roleName") String roleName);
}

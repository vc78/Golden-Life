package com.goldenlife.backend.modules.user.repository;

import com.goldenlife.backend.modules.user.entity.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {

    @Query("SELECT rp FROM RolePermission rp JOIN FETCH rp.permission p JOIN FETCH rp.role r WHERE r.roleId IN :roleIds")
    List<RolePermission> findAllByRoleIdsWithPermission(@Param("roleIds") Collection<Long> roleIds);
}

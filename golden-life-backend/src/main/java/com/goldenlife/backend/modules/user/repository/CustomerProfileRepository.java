package com.goldenlife.backend.modules.user.repository;

import com.goldenlife.backend.modules.user.entity.CustomerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {

    Optional<CustomerProfile> findByUser_UserId(Long userId);

    @Query("SELECT cp FROM CustomerProfile cp JOIN FETCH cp.user u WHERE u.userId = :userId")
    Optional<CustomerProfile> findWithUserByUserId(@Param("userId") Long userId);

    boolean existsByUser_UserId(Long userId);
}

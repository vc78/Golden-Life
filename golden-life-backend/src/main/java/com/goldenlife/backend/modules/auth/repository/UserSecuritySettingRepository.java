package com.goldenlife.backend.modules.auth.repository;

import com.goldenlife.backend.modules.auth.entity.UserSecuritySetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserSecuritySettingRepository extends JpaRepository<UserSecuritySetting, Long> {
    Optional<UserSecuritySetting> findByUser_UserId(Long userId);
}

package com.goldenlife.backend.modules.auth.repository;

import com.goldenlife.backend.modules.auth.entity.UserDevice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserDeviceRepository extends JpaRepository<UserDevice, Long> {

    Optional<UserDevice> findByUser_UserIdAndDeviceIdentifierHash(Long userId, String deviceIdentifierHash);
}

package com.goldenlife.backend.modules.inventory.integration;

import com.goldenlife.backend.modules.inventory.repository.WarehouseRepository;
import com.goldenlife.backend.modules.security.authorization.ResourceOwnershipChecker;
import com.goldenlife.backend.modules.security.enums.ResourceDomain;
import org.springframework.stereotype.Component;

/**
 * Verifies warehouse manager ownership against the database for Security domain checks.
 */
@Component
public class InventoryResourceOwnershipChecker implements ResourceOwnershipChecker {

    private final WarehouseRepository warehouseRepository;

    public InventoryResourceOwnershipChecker(WarehouseRepository warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }

    @Override
    public ResourceDomain supportedDomain() {
        return ResourceDomain.INVENTORY;
    }

    @Override
    public boolean isOwner(Long userId, Long resourceId) {
        if (userId == null || resourceId == null) {
            return false;
        }
        return warehouseRepository.existsByWarehouseIdAndManagerUser_UserId(resourceId, userId);
    }
}

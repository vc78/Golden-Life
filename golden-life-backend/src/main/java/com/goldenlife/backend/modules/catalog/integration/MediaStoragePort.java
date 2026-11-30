package com.goldenlife.backend.modules.catalog.integration;

/**
 * SPI boundary for validating/resolving media URLs with infrastructure/storage.
 */
public interface MediaStoragePort {

    boolean isValidMediaReference(String imageUrl);
}

package com.goldenlife.backend.modules.catalog;

import com.goldenlife.backend.modules.catalog.dto.request.BrandRequest;
import com.goldenlife.backend.modules.catalog.dto.request.CategoryRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductAttributeValueRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductCreateRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductDiscountRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductImageRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductReviewModerationRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductReviewRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductStatusUpdateRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductTagRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductVariantRequest;
import com.goldenlife.backend.modules.catalog.enums.DiscountType;
import com.goldenlife.backend.modules.catalog.enums.ImageType;
import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import com.goldenlife.backend.modules.catalog.enums.ProductType;
import com.goldenlife.backend.modules.catalog.enums.ReviewStatus;
import com.goldenlife.backend.modules.catalog.enums.UnitOfMeasure;
import com.goldenlife.backend.modules.catalog.integration.CatalogProductIntegrationService;
import com.goldenlife.backend.modules.catalog.integration.CatalogVariantSnapshot;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import com.goldenlife.backend.modules.user.service.UserAuthIntegrationService;
import com.goldenlife.backend.modules.user.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class CatalogModuleIntegrationTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private UserService userService;
    @Autowired
    private UserAuthIntegrationService authIntegrationService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRoleRepository userRoleRepository;
    @Autowired
    private CatalogProductIntegrationService catalogIntegrationService;

    private MockMvc mockMvc;

    private final List<Long> createdUserIds = new ArrayList<>();
    private final List<String> testMobiles = List.of("9022334455", "9022334466", "9022334477");
    private static final String TEST_PRODUCT_SLUG = "gl-int-turmeric-powder";
    private static final String TEST_VARIANT_SKU = "GL-INT-TURM-200G";
    private static final String TEST_ROOT_CAT_SLUG = "gl-int-groceries";
    private static final String TEST_CHILD_CAT_SLUG = "gl-int-spices";
    private static final String TEST_BRAND_SLUG = "gl-int-farm-brand";
    private static final String TEST_TAG_SLUG = "gl-int-organic";

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
        cleanup();
    }

    @AfterEach
    void tearDown() {
        cleanup();
    }

    private void cleanup() {
        List<Long> productIds = jdbcTemplate.queryForList(
                "SELECT product_id FROM products WHERE product_slug = ?", Long.class, TEST_PRODUCT_SLUG
        );
        for (Long pid : productIds) {
            jdbcTemplate.update("DELETE FROM product_reviews WHERE product_id = ?", pid);
            jdbcTemplate.update("DELETE FROM product_tag_mapping WHERE product_id = ?", pid);
            jdbcTemplate.update("DELETE FROM product_attribute_values WHERE product_id = ?", pid);
            jdbcTemplate.update("DELETE FROM product_images WHERE product_id = ?", pid);
            jdbcTemplate.update("DELETE FROM product_discounts WHERE product_id = ?", pid);
            jdbcTemplate.update("DELETE FROM product_price_history WHERE variant_id IN (SELECT variant_id FROM product_variants WHERE product_id = ?)", pid);
            jdbcTemplate.update("DELETE FROM product_variants WHERE product_id = ?", pid);
            jdbcTemplate.update("DELETE FROM products WHERE product_id = ?", pid);
        }
        jdbcTemplate.update("DELETE FROM product_variants WHERE sku = ?", TEST_VARIANT_SKU);
        jdbcTemplate.update("DELETE FROM product_tags WHERE tag_slug = ?", TEST_TAG_SLUG);
        jdbcTemplate.update("DELETE FROM product_categories WHERE category_slug = ?", TEST_CHILD_CAT_SLUG);
        jdbcTemplate.update("DELETE FROM product_categories WHERE category_slug = ?", TEST_ROOT_CAT_SLUG);
        jdbcTemplate.update("DELETE FROM brands WHERE brand_slug = ?", TEST_BRAND_SLUG);

        List<Long> ids = new ArrayList<>(createdUserIds);
        for (String mobile : testMobiles) {
            userRepository.findByMobileNumber(mobile).ifPresent(u -> ids.add(u.getUserId()));
        }
        for (Long userId : ids.stream().distinct().toList()) {
            jdbcTemplate.update("DELETE FROM product_reviews WHERE moderated_by = ?", userId);
            jdbcTemplate.update("DELETE FROM product_reviews WHERE customer_id IN (SELECT customer_id FROM customer_profiles WHERE user_id = ?)", userId);
            jdbcTemplate.update("DELETE FROM security_audit_logs WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_activity_logs WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_roles WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM customer_profiles WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM users WHERE user_id = ?", userId);
        }
        createdUserIds.clear();
    }

    @Test
    @DisplayName("Full catalog lifecycle: RBAC, category/brand/product/variant/discount/image/attr/tag, search, reviews, and Cart integration snapshot")
    void endToEndCatalogModuleWorkflow() throws Exception {
        // Setup users: INVENTORY_MANAGER admin, Customer A, Customer B
        var adminReg = userService.registerCustomer(new CustomerRegistrationRequest(
                "Catalog Manager", "cat.mgr@goldenlife.test", "9022334455", "MgrPass@2026"
        ));
        createdUserIds.add(adminReg.userId());
        authIntegrationService.markMobileVerified(adminReg.userId());
        Role inventoryRole = roleRepository.findByRoleName("SUPER_ADMIN").orElseThrow();
        userRoleRepository.save(new UserRole(userRepository.findById(adminReg.userId()).orElseThrow(), inventoryRole));

        var custAReg = userService.registerCustomer(new CustomerRegistrationRequest(
                "Catalog Cust A", "cat.custa@goldenlife.test", "9022334466", "CustPass@2026"
        ));
        createdUserIds.add(custAReg.userId());
        authIntegrationService.markMobileVerified(custAReg.userId());

        var custBReg = userService.registerCustomer(new CustomerRegistrationRequest(
                "Catalog Cust B", "cat.custb@goldenlife.test", "9022334477", "CustPass@2026"
        ));
        createdUserIds.add(custBReg.userId());
        authIntegrationService.markMobileVerified(custBReg.userId());

        // 1. Customer cannot access catalog admin creation endpoints (403 Forbidden)
        mockMvc.perform(post("/api/v1/catalog/admin/categories")
                        .with(user("9022334466").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryRequest(
                                null, "Unauthorized Cat", "unauth-cat", null, null, 1, true
                        ))))
                .andExpect(status().isForbidden());

        // 2. Admin creates Category hierarchy & Brand
        MvcResult rootCatRes = mockMvc.perform(post("/api/v1/catalog/admin/categories")
                        .with(user("9022334455").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryRequest(
                                null, "Integration Groceries", TEST_ROOT_CAT_SLUG, "Staples", null, 1, true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        Long rootCatId = extractDataNode(rootCatRes).get("categoryId").asLong();

        MvcResult childCatRes = mockMvc.perform(post("/api/v1/catalog/admin/categories")
                        .with(user("9022334455").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoryRequest(
                                rootCatId, "Integration Spices", TEST_CHILD_CAT_SLUG, "Pure spices", null, 2, true
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.parentCategoryId").value(rootCatId))
                .andReturn();
        Long childCatId = extractDataNode(childCatRes).get("categoryId").asLong();

        MvcResult brandRes = mockMvc.perform(post("/api/v1/catalog/admin/brands")
                        .with(user("9022334455").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BrandRequest(
                                "Golden Integration Farms", TEST_BRAND_SLUG, "Direct farm produce", null, null, "India", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        Long brandId = extractDataNode(brandRes).get("brandId").asLong();

        // 3. Create DRAFT product (hidden from public view)
        MvcResult prodRes = mockMvc.perform(post("/api/v1/catalog/admin/products")
                        .with(user("9022334455").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductCreateRequest(
                                childCatId, brandId, "Golden Salem Turmeric Powder", TEST_PRODUCT_SLUG,
                                "Sun-dried high-curcumin turmeric", "Pure turmeric powder",
                                "Golden Life Foods", ProductType.FOOD, new BigDecimal("5.00"),
                                "091030", "India", true, ProductStatus.DRAFT
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.productStatus").value("DRAFT"))
                .andReturn();
        Long productId = extractDataNode(prodRes).get("productId").asLong();

        // DRAFT product must NOT be exposed via public detail endpoint
        mockMvc.perform(get("/api/v1/catalog/products/" + productId)
                        .with(user("9022334466").roles("CUSTOMER")))
                .andExpect(status().isNotFound());

        // 4. Add variant, price history check, and discount
        MvcResult variantRes = mockMvc.perform(post("/api/v1/catalog/admin/products/" + productId + "/variants")
                        .with(user("9022334455").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductVariantRequest(
                                TEST_VARIANT_SKU, "8901234567890", "200g Pouch",
                                new BigDecimal("200.000"), UnitOfMeasure.GRAM,
                                new BigDecimal("120.00"), new BigDecimal("100.00"),
                                new BigDecimal("65.00"), true, "Launch price"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.sku").value(TEST_VARIANT_SKU))
                .andReturn();
        Long variantId = extractDataNode(variantRes).get("variantId").asLong();

        Integer historyRows = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM product_price_history WHERE variant_id = ?", Integer.class, variantId
        );
        assertEquals(1, historyRows);

        mockMvc.perform(post("/api/v1/catalog/admin/products/" + productId + "/discounts")
                        .with(user("9022334455").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductDiscountRequest(
                                variantId, "LAUNCH10", DiscountType.PERCENTAGE,
                                new BigDecimal("10.00"), 1L, new BigDecimal("25.00"),
                                LocalDateTime.now().minusHours(1), LocalDateTime.now().plusDays(7), true
                        ))))
                .andExpect(status().isCreated());

        // 5. Associate image URL + primary flag + seeded WEIGHT attribute (id=1) + tag
        MvcResult imageRes = mockMvc.perform(post("/api/v1/catalog/admin/products/" + productId + "/images")
                        .with(user("9022334455").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductImageRequest(
                                variantId, "https://cdn.goldenlife.test/products/turmeric-front.jpg",
                                "Front pouch view", ImageType.MAIN, 1, true
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.primaryImage").value(true))
                .andReturn();
        Long imageId = extractDataNode(imageRes).get("imageId").asLong();
        assertNotNull(imageId);

        jdbcTemplate.update(
                "INSERT IGNORE INTO product_attributes (attribute_id, attribute_name, attribute_code, data_type, unit_of_measure, is_filterable, is_required, is_active) VALUES (1, 'Weight', 'WEIGHT', 'DECIMAL', 'kg', 1, 0, 1)"
        );

        mockMvc.perform(put("/api/v1/catalog/admin/products/" + productId + "/attributes")
                        .with(user("9022334455").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new ProductAttributeValueRequest(1L, variantId, null, new BigDecimal("0.20"), null, null)
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attributeCode").value("WEIGHT"));

        MvcResult tagRes = mockMvc.perform(post("/api/v1/catalog/admin/tags")
                        .with(user("9022334455").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductTagRequest(
                                "Organic Certified", TEST_TAG_SLUG, "Certified organic harvest", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        Long tagId = extractDataNode(tagRes).get("tagId").asLong();

        mockMvc.perform(post("/api/v1/catalog/admin/products/" + productId + "/tags/" + tagId)
                        .with(user("9022334455").roles("SUPER_ADMIN")))
                .andExpect(status().isOk());

        // 6. Activate product -> visible on public search (by SKU/name, category, price, tag)
        mockMvc.perform(patch("/api/v1/catalog/admin/products/" + productId + "/status")
                        .with(user("9022334455").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductStatusUpdateRequest(ProductStatus.ACTIVE))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productStatus").value("ACTIVE"));

        mockMvc.perform(get("/api/v1/catalog/products/search")
                        .with(user("9022334466").roles("CUSTOMER"))
                        .param("query", TEST_VARIANT_SKU)
                        .param("categoryId", String.valueOf(childCatId))
                        .param("minPrice", "50")
                        .param("maxPrice", "150")
                        .param("tagSlug", TEST_TAG_SLUG))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].productId").value(productId))
                .andExpect(jsonPath("$.data.content[0].primaryImageUrl").value("https://cdn.goldenlife.test/products/turmeric-front.jpg"));

        // 7. Customer A submits review; Customer B cannot edit it (403); Admin approves it -> rating summary updates
        MvcResult reviewRes = mockMvc.perform(post("/api/v1/catalog/products/" + productId + "/reviews")
                        .with(user("9022334466").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductReviewRequest(
                                variantId, 5, "Aromatic", "Very fresh and vibrant color"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.reviewStatus").value("PENDING"))
                .andReturn();
        Long reviewId = extractDataNode(reviewRes).get("reviewId").asLong();

        mockMvc.perform(patch("/api/v1/catalog/products/" + productId + "/reviews/" + reviewId)
                        .with(user("9022334477").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductReviewRequest(
                                variantId, 1, "Tamper", "Should fail ownership check"
                        ))))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/catalog/admin/products/" + productId + "/reviews/" + reviewId + "/moderate")
                        .with(user("9022334455").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductReviewModerationRequest(ReviewStatus.APPROVED))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.reviewStatus").value("APPROVED"));

        mockMvc.perform(get("/api/v1/catalog/products/" + productId + "/rating")
                        .with(user("9022334466").roles("CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.approvedReviewCount").value(1))
                .andExpect(jsonPath("$.data.averageRating").value(5.00));

        // 8. Verify cross-module integration snapshot computes server-side effective price (100 - 10% = 90.00)
        Optional<CatalogVariantSnapshot> snapshotOpt = catalogIntegrationService.getPurchasableVariantSnapshot(variantId, 2);
        assertTrue(snapshotOpt.isPresent());
        CatalogVariantSnapshot snapshot = snapshotOpt.get();
        assertEquals(TEST_VARIANT_SKU, snapshot.sku());
        assertEquals(new BigDecimal("90.00"), snapshot.effectivePrice());
        assertEquals(new BigDecimal("5.00"), snapshot.gstRate());
    }

    private JsonNode extractDataNode(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }
}

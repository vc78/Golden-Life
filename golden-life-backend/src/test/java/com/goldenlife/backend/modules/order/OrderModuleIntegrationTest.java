package com.goldenlife.backend.modules.order;

import com.goldenlife.backend.modules.catalog.dto.request.BrandRequest;
import com.goldenlife.backend.modules.catalog.dto.request.CategoryRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductCreateRequest;
import com.goldenlife.backend.modules.catalog.dto.request.ProductVariantRequest;
import com.goldenlife.backend.modules.catalog.enums.ProductStatus;
import com.goldenlife.backend.modules.catalog.enums.ProductType;
import com.goldenlife.backend.modules.catalog.enums.UnitOfMeasure;
import com.goldenlife.backend.modules.catalog.service.BrandService;
import com.goldenlife.backend.modules.catalog.service.CategoryService;
import com.goldenlife.backend.modules.catalog.service.ProductService;
import com.goldenlife.backend.modules.catalog.service.ProductVariantService;
import com.goldenlife.backend.modules.inventory.dto.request.CreateWarehouseRequest;
import com.goldenlife.backend.modules.inventory.dto.request.StockReceiptRequest;
import com.goldenlife.backend.modules.inventory.enums.InventoryTransactionType;
import com.goldenlife.backend.modules.inventory.enums.WarehouseType;
import com.goldenlife.backend.modules.inventory.service.InventoryStockService;
import com.goldenlife.backend.modules.inventory.service.WarehouseManagementService;
import com.goldenlife.backend.modules.order.dto.request.CancelOrderRequest;
import com.goldenlife.backend.modules.order.dto.request.CreateOrderRequest;
import com.goldenlife.backend.modules.order.dto.request.OrderLineRequest;
import com.goldenlife.backend.modules.order.dto.request.UpdateOrderStatusRequest;
import com.goldenlife.backend.modules.order.enums.OrderStatus;
import com.goldenlife.backend.modules.order.enums.OrderType;
import com.goldenlife.backend.modules.user.dto.CustomerRegistrationRequest;
import com.goldenlife.backend.modules.user.dto.request.AddressCreateRequest;
import com.goldenlife.backend.modules.user.entity.Role;
import com.goldenlife.backend.modules.user.entity.UserRole;
import com.goldenlife.backend.modules.user.enums.AddressType;
import com.goldenlife.backend.modules.user.repository.RoleRepository;
import com.goldenlife.backend.modules.user.repository.UserRepository;
import com.goldenlife.backend.modules.user.repository.UserRoleRepository;
import com.goldenlife.backend.modules.user.service.UserAddressService;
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
import java.util.ArrayList;
import java.util.List;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class OrderModuleIntegrationTest {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private WarehouseManagementService warehouseManagementService;

    @Autowired
    private InventoryStockService inventoryStockService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserAuthIntegrationService authIntegrationService;
    @Autowired
    private UserAddressService addressService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRoleRepository userRoleRepository;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private BrandService brandService;
    @Autowired
    private ProductService productService;
    @Autowired
    private ProductVariantService variantService;

    private MockMvc mockMvc;
    private final List<Long> createdUserIds = new ArrayList<>();
    private final List<String> testMobiles = List.of("9033445566", "9033445577", "9033445588");
    private static final String TEST_PRODUCT_SLUG = "gl-ord-int-ghee";
    private static final String TEST_SKU = "GL-ORD-INT-GHEE-500ML";
    private static final String TEST_CAT_SLUG = "gl-ord-int-cat";
    private static final String TEST_BRAND_SLUG = "gl-ord-int-brand";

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
        List<Long> ids = new ArrayList<>(createdUserIds);
        for (String mobile : testMobiles) {
            userRepository.findByMobileNumber(mobile).ifPresent(u -> ids.add(u.getUserId()));
        }
        for (Long userId : ids.stream().distinct().toList()) {
            List<Long> orderIds = jdbcTemplate.queryForList(
                    "SELECT order_id FROM orders WHERE user_id = ?", Long.class, userId
            );
            for (Long oid : orderIds) {
                jdbcTemplate.update("DELETE FROM payment_gateway_logs WHERE payment_id IN (SELECT payment_id FROM payments WHERE order_id = ?)", oid);
                jdbcTemplate.update("DELETE FROM payment_audit_logs WHERE payment_id IN (SELECT payment_id FROM payments WHERE order_id = ?)", oid);
                jdbcTemplate.update("DELETE FROM payment_transactions WHERE payment_id IN (SELECT payment_id FROM payments WHERE order_id = ?)", oid);
                jdbcTemplate.update("DELETE FROM payments WHERE order_id = ?", oid);
                jdbcTemplate.update("DELETE FROM inventory_reservations WHERE order_id = ?", oid);
                jdbcTemplate.update("DELETE FROM order_refunds WHERE order_id = ?", oid);
                jdbcTemplate.update("DELETE FROM order_return_items WHERE return_id IN (SELECT return_id FROM order_returns WHERE order_id = ?)", oid);
                jdbcTemplate.update("DELETE FROM order_returns WHERE order_id = ?", oid);
                jdbcTemplate.update("DELETE FROM order_cancellations WHERE order_id = ?", oid);
                jdbcTemplate.update("DELETE FROM order_invoices WHERE order_id = ?", oid);
                jdbcTemplate.update("DELETE FROM order_shipments WHERE order_id = ?", oid);
                jdbcTemplate.update("DELETE FROM order_notes WHERE order_id = ?", oid);
                jdbcTemplate.update("DELETE FROM order_status_history WHERE order_id = ?", oid);
                jdbcTemplate.update("DELETE FROM order_addresses WHERE order_id = ?", oid);
                jdbcTemplate.update("DELETE FROM order_items WHERE order_id = ?", oid);
                jdbcTemplate.update("DELETE FROM orders WHERE order_id = ?", oid);
            }
        }
        List<Long> pids = jdbcTemplate.queryForList("SELECT product_id FROM products WHERE product_slug = ?", Long.class, TEST_PRODUCT_SLUG);
        for (Long pid : pids) {
            jdbcTemplate.update("DELETE FROM inventory_transactions WHERE variant_id IN (SELECT variant_id FROM product_variants WHERE product_id = ?)", pid);
            jdbcTemplate.update("DELETE FROM inventory_batches WHERE variant_id IN (SELECT variant_id FROM product_variants WHERE product_id = ?)", pid);
            jdbcTemplate.update("DELETE FROM inventory_stock WHERE variant_id IN (SELECT variant_id FROM product_variants WHERE product_id = ?)", pid);
            jdbcTemplate.update("DELETE FROM product_price_history WHERE variant_id IN (SELECT variant_id FROM product_variants WHERE product_id = ?)", pid);
            jdbcTemplate.update("DELETE FROM product_variants WHERE product_id = ?", pid);
            jdbcTemplate.update("DELETE FROM products WHERE product_id = ?", pid);
        }
        jdbcTemplate.update("DELETE FROM warehouses WHERE warehouse_code = ?", "WH-ORD-INT");
        jdbcTemplate.update("DELETE FROM product_variants WHERE sku = ?", TEST_SKU);
        jdbcTemplate.update("DELETE FROM product_categories WHERE category_slug = ?", TEST_CAT_SLUG);
        jdbcTemplate.update("DELETE FROM brands WHERE brand_slug = ?", TEST_BRAND_SLUG);
        for (Long userId : ids.stream().distinct().toList()) {
            jdbcTemplate.update("DELETE FROM security_audit_logs WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM user_activity_logs WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM customer_addresses WHERE customer_id IN (SELECT customer_id FROM customer_profiles WHERE user_id = ?)", userId);
            jdbcTemplate.update("DELETE FROM user_roles WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM customer_profiles WHERE user_id = ?", userId);
            jdbcTemplate.update("DELETE FROM users WHERE user_id = ?", userId);
        }
        createdUserIds.clear();
    }

    @Test
    @DisplayName("End-to-end Order creation, IDOR isolation, status progression, invoice, and cancellation")
    void endToEndOrderLifecycleIntegration() throws Exception {
        var adminReg = userService.registerCustomer(new CustomerRegistrationRequest(
                "Order Admin", "ord.admin@goldenlife.test", "9033445566", "AdminPass@2026"
        ));
        createdUserIds.add(adminReg.userId());
        authIntegrationService.markMobileVerified(adminReg.userId());
        Role superAdminRole = roleRepository.findByRoleName("SUPER_ADMIN").orElseThrow();
        userRoleRepository.save(new UserRole(userRepository.findById(adminReg.userId()).orElseThrow(), superAdminRole));

        var custAReg = userService.registerCustomer(new CustomerRegistrationRequest(
                "Order Buyer A", "ord.buyera@goldenlife.test", "9033445577", "CustPass@2026"
        ));
        createdUserIds.add(custAReg.userId());
        authIntegrationService.markMobileVerified(custAReg.userId());

        var custBReg = userService.registerCustomer(new CustomerRegistrationRequest(
                "Order Buyer B", "ord.buyerb@goldenlife.test", "9033445588", "CustPass@2026"
        ));
        createdUserIds.add(custBReg.userId());
        authIntegrationService.markMobileVerified(custBReg.userId());

        var address = addressService.addAddress(custAReg.userId(), new AddressCreateRequest(
                AddressType.HOME, "Order Buyer A", "9033445577", "10 Residency Rd",
                null, null, "Bengaluru", "Bengaluru Urban", "Karnataka", "India", "560025", true
        ));

        var cat = categoryService.createCategory(new CategoryRequest(null, "Dairy Int", TEST_CAT_SLUG, null, null, 1, true));
        var brand = brandService.createBrand(new BrandRequest("Golden Int Dairy", TEST_BRAND_SLUG, null, null, null, "India", true));
        var prod = productService.createProduct(new ProductCreateRequest(
                cat.categoryId(), brand.brandId(), "Pure Cow Ghee", TEST_PRODUCT_SLUG,
                "Traditional cow ghee", "Ghee", "Golden Life", ProductType.FOOD,
                new BigDecimal("12.00"), "0405", "India", true, ProductStatus.DRAFT
        ));
        productService.updateProductStatus(prod.productId(), ProductStatus.ACTIVE);
        var variant = variantService.createVariant(prod.productId(), new ProductVariantRequest(
                TEST_SKU, null, "500ml Jar", new BigDecimal("500.000"), UnitOfMeasure.MILLILITRE,
                new BigDecimal("600.00"), new BigDecimal("500.00"), new BigDecimal("350.00"), true, "Init"
        ), adminReg.userId());

        var wh = warehouseManagementService.createWarehouse(new CreateWarehouseRequest(
                "WH-ORD-INT", "Order Int Warehouse", WarehouseType.CENTRAL, null,
                null, null, null, "Plot 1", null, "Bengaluru", null, "Karnataka", "India", "560025"
        ));
        var adminUser = userRepository.findById(adminReg.userId()).orElseThrow();
        inventoryStockService.recordInboundReceipt(new StockReceiptRequest(
                wh.warehouseId(), null, variant.variantId(), null, null,
                "BATCH-ORD-INT", null, null, new BigDecimal("20.000"), new BigDecimal("350.00"),
                InventoryTransactionType.PURCHASE_RECEIPT, "INIT", null, null, "Initial stock"
        ), adminUser);

        MvcResult createdRes = mockMvc.perform(post("/api/v1/orders")
                        .with(user("9033445577").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateOrderRequest(
                                address.addressId(), null, OrderType.PRODUCT, null, "ord-idem-" + System.nanoTime(), "Ring bell",
                                List.of(new OrderLineRequest(variant.variantId(), new BigDecimal("2")))
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.orderStatus").value("PENDING_CONFIRMATION"))
                .andExpect(jsonPath("$.data.grandTotal").value(1000.00))
                .andReturn();
        Long orderId = extractDataNode(createdRes).get("orderId").asLong();

        // Customer B blocked from viewing Customer A's order (403)
        mockMvc.perform(get("/api/v1/orders/" + orderId)
                        .with(user("9033445588").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        // Customer blocked from admin order search (403)
        mockMvc.perform(get("/api/v1/admin/orders")
                        .with(user("9033445577").roles("CUSTOMER")))
                .andExpect(status().isForbidden());

        // Admin confirms order and generates invoice
        mockMvc.perform(patch("/api/v1/admin/orders/" + orderId + "/status")
                        .with(user("9033445566").roles("SUPER_ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new UpdateOrderStatusRequest(OrderStatus.CONFIRMED, "Payment verified"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderStatus").value("CONFIRMED"));

        mockMvc.perform(post("/api/v1/admin/orders/" + orderId + "/invoice")
                        .with(user("9033445566").roles("SUPER_ADMIN")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.invoiceStatus").value("ISSUED"));

        // Customer cancels confirmed order
        mockMvc.perform(post("/api/v1/orders/" + orderId + "/cancel")
                        .with(user("9033445577").roles("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CancelOrderRequest("Need later", null, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.cancellationStatus").value("PROCESSED"));
    }

    private JsonNode extractDataNode(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }
}

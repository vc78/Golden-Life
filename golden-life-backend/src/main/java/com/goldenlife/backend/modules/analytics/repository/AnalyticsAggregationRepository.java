package com.goldenlife.backend.modules.analytics.repository;

import com.goldenlife.backend.modules.analytics.dto.response.AnalyticsCommonDtos.BreakdownItem;
import com.goldenlife.backend.modules.analytics.dto.response.AnalyticsCommonDtos.TimeSeriesPoint;
import com.goldenlife.backend.modules.analytics.dto.response.OperationsAnalyticsDtos.SupplierScoreItem;
import com.goldenlife.backend.modules.analytics.dto.response.SalesAnalyticsResponse.ProductSalesRankItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Read-only database aggregation repository executing single-pass SQL projections
 * across transactional tables without N+1 queries or join-multiplied totals.
 */
@Repository
public class AnalyticsAggregationRepository {

    private final NamedParameterJdbcTemplate jdbc;

    public AnalyticsAggregationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbc = new NamedParameterJdbcTemplate(jdbcTemplate);
    }

    public record OrderAggregates(
            long totalOrders,
            long nonCancelledOrders,
            long completedOrders,
            long cancelledOrders,
            BigDecimal grossOrderValue
    ) {
    }

    public record CustomerAggregates(
            long totalCustomers,
            long activeCustomers,
            long inactiveCustomers,
            long newRegistrations
    ) {
    }

    public record CustomerOrderAggregates(
            long orderingCustomers,
            long repeatCustomers,
            BigDecimal totalNonCancelledSpend
    ) {
    }

    public record MembershipAggregates(
            long totalApplications,
            long pendingApplications,
            long rejectedApplications,
            long activeMemberships,
            long newActivationsInPeriod,
            BigDecimal membershipRevenueCollected,
            long benefitUsageRequests,
            long completedBenefitUsages,
            long kitsDelivered,
            long kitsPendingDispatch
    ) {
    }

    public record InventoryAggregates(
            BigDecimal totalStockUnits,
            BigDecimal reservedStockUnits,
            BigDecimal damagedStockUnits,
            BigDecimal availableStockUnits,
            long openAlertsCount,
            long activeReservationsCount,
            long pendingAdjustmentsCount,
            long expiringSoonBatchesCount,
            long expiredBatchesCount
    ) {
    }

    public record ProcurementAggregates(
            long totalPurchaseOrders,
            long openPurchaseOrders,
            long overduePurchaseOrders,
            BigDecimal totalProcurementSpend,
            long totalGoodsReceipts,
            long acceptedGoodsReceipts,
            long unpaidInvoicesCount,
            BigDecimal outstandingPayablesAmount
    ) {
    }

    public record DeliveryAggregates(
            long totalAssignments,
            long deliveredAssignments,
            long pendingAssignments,
            long failedAssignments,
            long denominatorAssignments,
            long totalAttempts,
            long failedAttempts
    ) {
    }

    public record SupportAggregates(
            long totalTickets,
            long openTickets,
            long resolvedOrClosedTickets,
            BigDecimal averageFirstResponseMinutes,
            BigDecimal averageResolutionMinutes,
            long slaEvaluatedTickets,
            long slaCompliantTickets
    ) {
    }

    public record FinanceAggregates(
            BigDecimal totalIncoming,
            BigDecimal totalOutgoing,
            BigDecimal totalApprovedExpenses,
            BigDecimal paidExpenses,
            BigDecimal activeBankBalance,
            long openFinancialPeriods,
            long pendingReconciliations
    ) {
    }

    public record MarketingAggregates(
            long totalCampaigns,
            long activeCampaigns,
            BigDecimal totalBudget,
            BigDecimal totalActualSpend,
            long activePromotions,
            long appliedCouponRedemptions,
            BigDecimal totalCouponDiscount
    ) {
    }

    public OrderAggregates fetchOrderAggregates(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT COUNT(*) AS total_orders,
                       COALESCE(SUM(CASE WHEN order_status <> 'CANCELLED' THEN 1 ELSE 0 END), 0) AS non_cancelled_orders,
                       COALESCE(SUM(CASE WHEN order_status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS completed_orders,
                       COALESCE(SUM(CASE WHEN order_status = 'CANCELLED' THEN 1 ELSE 0 END), 0) AS cancelled_orders,
                       COALESCE(SUM(CASE WHEN order_status <> 'CANCELLED' THEN grand_total ELSE 0 END), 0.00) AS gross_order_value
                FROM orders
                WHERE created_at >= :fromTs AND created_at <= :toTs
                """;
        return jdbc.queryForObject(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new OrderAggregates(
                rs.getLong("total_orders"),
                rs.getLong("non_cancelled_orders"),
                rs.getLong("completed_orders"),
                rs.getLong("cancelled_orders"),
                nonNullMoney(rs.getBigDecimal("gross_order_value"))
        ));
    }

    public BigDecimal fetchConfirmedPaymentTotal(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT COALESCE(SUM(payment_amount), 0.00)
                FROM payments
                WHERE payment_status IN ('CAPTURED', 'PARTIALLY_REFUNDED', 'REFUNDED')
                  AND COALESCE(captured_at, initiated_at) >= :fromTs
                  AND COALESCE(captured_at, initiated_at) <= :toTs
                """;
        return nonNullMoney(jdbc.queryForObject(sql, dateTimeParams(fromTs, toTs), BigDecimal.class));
    }

    public BigDecimal fetchProcessedRefundTotal(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT COALESCE(SUM(refund_amount), 0.00)
                FROM payment_refunds
                WHERE refund_status = 'PROCESSED'
                  AND COALESCE(processed_at, requested_at) >= :fromTs
                  AND COALESCE(processed_at, requested_at) <= :toTs
                """;
        return nonNullMoney(jdbc.queryForObject(sql, dateTimeParams(fromTs, toTs), BigDecimal.class));
    }

    public List<TimeSeriesPoint> fetchSalesTrend(LocalDateTime fromTs, LocalDateTime toTs, String dateFormat) {
        String sql = String.format("""
                SELECT DATE_FORMAT(created_at, '%s') AS bucket,
                       COUNT(*) AS order_count,
                       COALESCE(SUM(CASE WHEN order_status <> 'CANCELLED' THEN grand_total ELSE 0 END), 0.00) AS gross_amt,
                       COALESCE(SUM(CASE WHEN order_status = 'CANCELLED' THEN grand_total ELSE 0 END), 0.00) AS cancelled_amt
                FROM orders
                WHERE created_at >= :fromTs AND created_at <= :toTs
                GROUP BY bucket
                ORDER BY bucket ASC
                """, dateFormat);
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new TimeSeriesPoint(
                rs.getString("bucket"),
                rs.getLong("order_count"),
                nonNullMoney(rs.getBigDecimal("gross_amt")),
                nonNullMoney(rs.getBigDecimal("cancelled_amt"))
        ));
    }

    public List<ProductSalesRankItem> fetchTopSellingProducts(LocalDateTime fromTs, LocalDateTime toTs, int limit) {
        String sql = """
                SELECT p.product_id,
                       p.product_name,
                       COALESCE(SUM(oi.quantity - oi.cancelled_quantity), 0.000) AS units_sold,
                       COALESCE(SUM(oi.line_total), 0.00) AS revenue
                FROM order_items oi
                JOIN orders o ON o.order_id = oi.order_id
                JOIN product_variants pv ON pv.variant_id = oi.variant_id
                JOIN products p ON p.product_id = pv.product_id
                WHERE o.order_status <> 'CANCELLED'
                  AND o.created_at >= :fromTs AND o.created_at <= :toTs
                GROUP BY p.product_id, p.product_name
                ORDER BY revenue DESC, units_sold DESC
                LIMIT :limit
                """;
        MapSqlParameterSource params = dateTimeParams(fromTs, toTs).addValue("limit", limit);
        return jdbc.query(sql, params, (rs, rowNum) -> new ProductSalesRankItem(
                rs.getLong("product_id"),
                rs.getString("product_name"),
                nonNullQty(rs.getBigDecimal("units_sold")),
                nonNullMoney(rs.getBigDecimal("revenue"))
        ));
    }

    public List<BreakdownItem> fetchCategorySales(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT CAST(pc.category_id AS CHAR) AS cat_key,
                       pc.category_name AS cat_name,
                       COUNT(DISTINCT o.order_id) AS order_count,
                       COALESCE(SUM(oi.line_total), 0.00) AS revenue
                FROM order_items oi
                JOIN orders o ON o.order_id = oi.order_id
                JOIN product_variants pv ON pv.variant_id = oi.variant_id
                JOIN products p ON p.product_id = pv.product_id
                JOIN product_categories pc ON pc.category_id = p.category_id
                WHERE o.order_status <> 'CANCELLED'
                  AND o.created_at >= :fromTs AND o.created_at <= :toTs
                GROUP BY pc.category_id, pc.category_name
                ORDER BY revenue DESC
                """;
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new BreakdownItem(
                rs.getString("cat_key"),
                rs.getString("cat_name"),
                rs.getLong("order_count"),
                nonNullMoney(rs.getBigDecimal("revenue"))
        ));
    }

    public CustomerAggregates fetchCustomerAggregates(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT COUNT(DISTINCT cp.user_id) AS total_customers,
                       COALESCE(SUM(CASE WHEN u.account_status = 'ACTIVE' THEN 1 ELSE 0 END), 0) AS active_customers,
                       COALESCE(SUM(CASE WHEN u.account_status <> 'ACTIVE' THEN 1 ELSE 0 END), 0) AS inactive_customers,
                       COALESCE(SUM(CASE WHEN u.created_at >= :fromTs AND u.created_at <= :toTs THEN 1 ELSE 0 END), 0) AS new_registrations
                FROM customer_profiles cp
                JOIN users u ON u.user_id = cp.user_id
                """;
        return jdbc.queryForObject(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new CustomerAggregates(
                rs.getLong("total_customers"),
                rs.getLong("active_customers"),
                rs.getLong("inactive_customers"),
                rs.getLong("new_registrations")
        ));
    }

    public CustomerOrderAggregates fetchCustomerOrderAggregates(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT COUNT(*) AS ordering_customers,
                       COALESCE(SUM(CASE WHEN order_cnt >= 2 THEN 1 ELSE 0 END), 0) AS repeat_customers,
                       COALESCE(SUM(total_spend), 0.00) AS total_spend
                FROM (
                    SELECT o.user_id, COUNT(*) AS order_cnt, COALESCE(SUM(o.grand_total), 0.00) AS total_spend
                    FROM orders o
                    WHERE o.order_status <> 'CANCELLED'
                      AND o.created_at >= :fromTs AND o.created_at <= :toTs
                    GROUP BY o.user_id
                ) t
                """;
        return jdbc.queryForObject(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new CustomerOrderAggregates(
                rs.getLong("ordering_customers"),
                rs.getLong("repeat_customers"),
                nonNullMoney(rs.getBigDecimal("total_spend"))
        ));
    }

    public List<TimeSeriesPoint> fetchCustomerRegistrationTrend(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT DATE_FORMAT(u.created_at, '%Y-%m-%d') AS bucket,
                       COUNT(*) AS reg_count
                FROM customer_profiles cp
                JOIN users u ON u.user_id = cp.user_id
                WHERE u.created_at >= :fromTs AND u.created_at <= :toTs
                GROUP BY bucket
                ORDER BY bucket ASC
                """;
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new TimeSeriesPoint(
                rs.getString("bucket"),
                rs.getLong("reg_count"),
                BigDecimal.ZERO,
                BigDecimal.ZERO
        ));
    }

    public List<BreakdownItem> fetchCustomerOrderFrequencySegments(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT segment,
                       COUNT(*) AS customer_count,
                       COALESCE(SUM(total_spend), 0.00) AS segment_spend
                FROM (
                    SELECT o.user_id,
                           CASE
                               WHEN COUNT(*) = 1 THEN '1_ORDER'
                               WHEN COUNT(*) BETWEEN 2 AND 3 THEN '2_TO_3_ORDERS'
                               ELSE '4_PLUS_ORDERS'
                           END AS segment,
                           COALESCE(SUM(o.grand_total), 0.00) AS total_spend
                    FROM orders o
                    WHERE o.order_status <> 'CANCELLED'
                      AND o.created_at >= :fromTs AND o.created_at <= :toTs
                    GROUP BY o.user_id
                ) seg
                GROUP BY segment
                ORDER BY customer_count DESC
                """;
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new BreakdownItem(
                rs.getString("segment"),
                rs.getString("segment").replace('_', ' '),
                rs.getLong("customer_count"),
                nonNullMoney(rs.getBigDecimal("segment_spend"))
        ));
    }

    public MembershipAggregates fetchMembershipAggregates(LocalDateTime fromTs, LocalDateTime toTs) {
        String appSql = """
                SELECT COUNT(*) AS total_apps,
                       COALESCE(SUM(CASE WHEN application_status IN ('SUBMITTED','UNDER_REVIEW','PAYMENT_PENDING') THEN 1 ELSE 0 END), 0) AS pending_apps,
                       COALESCE(SUM(CASE WHEN application_status = 'REJECTED' THEN 1 ELSE 0 END), 0) AS rejected_apps
                FROM membership_applications
                WHERE submitted_at >= :fromTs AND submitted_at <= :toTs
                """;
        var apps = jdbc.queryForMap(appSql, dateTimeParams(fromTs, toTs));

        String memSql = """
                SELECT COALESCE(SUM(CASE WHEN membership_status = 'ACTIVE' THEN 1 ELSE 0 END), 0) AS active_count,
                       COALESCE(SUM(CASE WHEN activation_date >= :fromTs AND activation_date <= :toTs THEN 1 ELSE 0 END), 0) AS period_activations
                FROM customer_memberships
                """;
        var mems = jdbc.queryForMap(memSql, dateTimeParams(fromTs, toTs));

        String revSql = """
                SELECT COALESCE(SUM(amount), 0.00)
                FROM membership_payments
                WHERE payment_status = 'SUCCESS'
                  AND COALESCE(paid_at, created_at) >= :fromTs
                  AND COALESCE(paid_at, created_at) <= :toTs
                """;
        BigDecimal memRevenue = nonNullMoney(jdbc.queryForObject(revSql, dateTimeParams(fromTs, toTs), BigDecimal.class));

        String usageSql = """
                SELECT COUNT(*) AS total_usage,
                       COALESCE(SUM(CASE WHEN usage_status = 'COMPLETED' THEN 1 ELSE 0 END), 0) AS completed_usage
                FROM membership_benefit_usage
                WHERE requested_at >= :fromTs AND requested_at <= :toTs
                """;
        var usage = jdbc.queryForMap(usageSql, dateTimeParams(fromTs, toTs));

        String kitSql = """
                SELECT COALESCE(SUM(CASE WHEN kit_status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS kits_delivered,
                       COALESCE(SUM(CASE WHEN kit_status IN ('NOT_PREPARED','PREPARING','READY') THEN 1 ELSE 0 END), 0) AS kits_pending
                FROM membership_kits
                """;
        var kits = jdbc.queryForMap(kitSql, new MapSqlParameterSource());

        return new MembershipAggregates(
                toLong(apps.get("total_apps")),
                toLong(apps.get("pending_apps")),
                toLong(apps.get("rejected_apps")),
                toLong(mems.get("active_count")),
                toLong(mems.get("period_activations")),
                memRevenue,
                toLong(usage.get("total_usage")),
                toLong(usage.get("completed_usage")),
                toLong(kits.get("kits_delivered")),
                toLong(kits.get("kits_pending"))
        );
    }

    public List<BreakdownItem> fetchMembershipPlanDistribution() {
        String sql = """
                SELECT mp.plan_code,
                       mp.plan_name,
                       COUNT(cm.membership_id) AS member_count,
                       COALESCE(SUM(mp.membership_fee), 0.00) AS plan_fee_sum
                FROM membership_plans mp
                LEFT JOIN customer_memberships cm
                       ON cm.membership_plan_id = mp.membership_plan_id
                      AND cm.membership_status = 'ACTIVE'
                GROUP BY mp.membership_plan_id, mp.plan_code, mp.plan_name
                ORDER BY member_count DESC
                """;
        return jdbc.query(sql, new MapSqlParameterSource(), (rs, rowNum) -> new BreakdownItem(
                rs.getString("plan_code"),
                rs.getString("plan_name"),
                rs.getLong("member_count"),
                nonNullMoney(rs.getBigDecimal("plan_fee_sum"))
        ));
    }

    public long countTotalProducts() {
        Long cnt = jdbc.queryForObject("SELECT COUNT(*) FROM products", new MapSqlParameterSource(), Long.class);
        return cnt != null ? cnt : 0L;
    }

    public long countActiveProducts() {
        Long cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM products WHERE product_status = 'ACTIVE'",
                new MapSqlParameterSource(), Long.class);
        return cnt != null ? cnt : 0L;
    }

    public long countLowStockProducts(BigDecimal threshold) {
        String sql = """
                SELECT COUNT(*)
                FROM inventory_stock
                WHERE available_quantity <= :threshold
                """;
        Long cnt = jdbc.queryForObject(sql, new MapSqlParameterSource("threshold", threshold), Long.class);
        return cnt != null ? cnt : 0L;
    }

    public long countOutOfStockProducts() {
        Long cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM inventory_stock WHERE available_quantity <= 0",
                new MapSqlParameterSource(), Long.class);
        return cnt != null ? cnt : 0L;
    }

    public record ReviewAggregate(long approvedCount, BigDecimal averageRating) {
    }

    public ReviewAggregate fetchProductReviewAggregate() {
        String sql = """
                SELECT COUNT(*) AS review_cnt,
                       COALESCE(AVG(rating), 0.00) AS avg_rating
                FROM product_reviews
                WHERE review_status = 'APPROVED'
                """;
        return jdbc.queryForObject(sql, new MapSqlParameterSource(), (rs, rowNum) -> new ReviewAggregate(
                rs.getLong("review_cnt"),
                nonNullMoney(rs.getBigDecimal("avg_rating"))
        ));
    }

    public List<BreakdownItem> fetchBrandSales(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT CAST(b.brand_id AS CHAR) AS brand_key,
                       b.brand_name,
                       COUNT(DISTINCT o.order_id) AS order_count,
                       COALESCE(SUM(oi.line_total), 0.00) AS revenue
                FROM order_items oi
                JOIN orders o ON o.order_id = oi.order_id
                JOIN product_variants pv ON pv.variant_id = oi.variant_id
                JOIN products p ON p.product_id = pv.product_id
                JOIN brands b ON b.brand_id = p.brand_id
                WHERE o.order_status <> 'CANCELLED'
                  AND o.created_at >= :fromTs AND o.created_at <= :toTs
                GROUP BY b.brand_id, b.brand_name
                ORDER BY revenue DESC
                """;
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new BreakdownItem(
                rs.getString("brand_key"),
                rs.getString("brand_name"),
                rs.getLong("order_count"),
                nonNullMoney(rs.getBigDecimal("revenue"))
        ));
    }

    public InventoryAggregates fetchInventoryAggregates() {
        String stockSql = """
                SELECT COALESCE(SUM(total_quantity), 0.000) AS total_qty,
                       COALESCE(SUM(reserved_quantity), 0.000) AS reserved_qty,
                       COALESCE(SUM(damaged_quantity), 0.000) AS damaged_qty,
                       COALESCE(SUM(available_quantity), 0.000) AS available_qty
                FROM inventory_stock
                """;
        var s = jdbc.queryForMap(stockSql, new MapSqlParameterSource());

        Long openAlerts = jdbc.queryForObject(
                "SELECT COUNT(*) FROM inventory_alerts WHERE alert_status = 'OPEN'",
                new MapSqlParameterSource(), Long.class);
        Long activeRes = jdbc.queryForObject(
                "SELECT COUNT(*) FROM inventory_reservations WHERE reservation_status = 'ACTIVE'",
                new MapSqlParameterSource(), Long.class);
        Long pendingAdj = jdbc.queryForObject(
                "SELECT COUNT(*) FROM inventory_adjustments WHERE adjustment_status = 'PENDING'",
                new MapSqlParameterSource(), Long.class);
        Long expSoon = jdbc.queryForObject(
                "SELECT COUNT(*) FROM inventory_batches WHERE batch_status = 'ACTIVE' AND available_quantity > 0 AND expiry_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY)",
                new MapSqlParameterSource(), Long.class);
        Long expired = jdbc.queryForObject(
                "SELECT COUNT(*) FROM inventory_batches WHERE batch_status = 'EXPIRED' OR (batch_status = 'ACTIVE' AND expiry_date < CURDATE())",
                new MapSqlParameterSource(), Long.class);

        return new InventoryAggregates(
                nonNullQty((BigDecimal) s.get("total_qty")),
                nonNullQty((BigDecimal) s.get("reserved_qty")),
                nonNullQty((BigDecimal) s.get("damaged_qty")),
                nonNullQty((BigDecimal) s.get("available_qty")),
                openAlerts != null ? openAlerts : 0L,
                activeRes != null ? activeRes : 0L,
                pendingAdj != null ? pendingAdj : 0L,
                expSoon != null ? expSoon : 0L,
                expired != null ? expired : 0L
        );
    }

    public List<BreakdownItem> fetchWarehouseStockBreakdown() {
        String sql = """
                SELECT w.warehouse_code,
                       w.warehouse_name,
                       COUNT(DISTINCT s.variant_id) AS sku_count,
                       COALESCE(SUM(s.available_quantity), 0.000) AS available_units
                FROM warehouses w
                LEFT JOIN inventory_stock s ON s.warehouse_id = w.warehouse_id
                GROUP BY w.warehouse_id, w.warehouse_code, w.warehouse_name
                ORDER BY available_units DESC
                """;
        return jdbc.query(sql, new MapSqlParameterSource(), (rs, rowNum) -> new BreakdownItem(
                rs.getString("warehouse_code"),
                rs.getString("warehouse_name"),
                rs.getLong("sku_count"),
                nonNullQty(rs.getBigDecimal("available_units"))
        ));
    }

    public List<BreakdownItem> fetchInventoryMovementSummary(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT transaction_type,
                       stock_direction,
                       COUNT(*) AS txn_count,
                       COALESCE(SUM(quantity), 0.000) AS qty_sum
                FROM inventory_transactions
                WHERE created_at >= :fromTs AND created_at <= :toTs
                GROUP BY transaction_type, stock_direction
                ORDER BY txn_count DESC
                """;
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new BreakdownItem(
                rs.getString("transaction_type") + "_" + rs.getString("stock_direction"),
                rs.getString("transaction_type") + " (" + rs.getString("stock_direction") + ")",
                rs.getLong("txn_count"),
                nonNullQty(rs.getBigDecimal("qty_sum"))
        ));
    }

    public List<BreakdownItem> fetchFastMovingVariants(LocalDateTime fromTs, LocalDateTime toTs, int limit) {
        String sql = """
                SELECT pv.sku,
                       pv.variant_name,
                       COUNT(*) AS sale_txns,
                       COALESCE(SUM(t.quantity), 0.000) AS units_moved
                FROM inventory_transactions t
                JOIN product_variants pv ON pv.variant_id = t.variant_id
                WHERE t.transaction_type = 'SALE'
                  AND t.created_at >= :fromTs AND t.created_at <= :toTs
                GROUP BY pv.variant_id, pv.sku, pv.variant_name
                ORDER BY units_moved DESC
                LIMIT :limit
                """;
        MapSqlParameterSource params = dateTimeParams(fromTs, toTs).addValue("limit", limit);
        return jdbc.query(sql, params, (rs, rowNum) -> new BreakdownItem(
                rs.getString("sku"),
                rs.getString("variant_name"),
                rs.getLong("sale_txns"),
                nonNullQty(rs.getBigDecimal("units_moved"))
        ));
    }

    public ProcurementAggregates fetchProcurementAggregates(LocalDate fromDate, LocalDate toDate) {
        String poSql = """
                SELECT COUNT(*) AS total_pos,
                       COALESCE(SUM(CASE WHEN purchase_order_status IN ('DRAFT','PENDING_APPROVAL','APPROVED','SENT','CONFIRMED','PARTIALLY_RECEIVED') THEN 1 ELSE 0 END), 0) AS open_pos,
                       COALESCE(SUM(CASE WHEN purchase_order_status IN ('APPROVED','SENT','CONFIRMED','PARTIALLY_RECEIVED')
                                          AND expected_delivery_date IS NOT NULL
                                          AND expected_delivery_date < CURDATE() THEN 1 ELSE 0 END), 0) AS overdue_pos,
                       COALESCE(SUM(CASE WHEN purchase_order_status <> 'CANCELLED' THEN total_amount ELSE 0 END), 0.00) AS total_spend
                FROM purchase_orders
                WHERE order_date >= :fromDate AND order_date <= :toDate
                """;
        var po = jdbc.queryForMap(poSql, dateParams(fromDate, toDate));

        String grnSql = """
                SELECT COUNT(*) AS total_grns,
                       COALESCE(SUM(CASE WHEN received_status = 'ACCEPTED' THEN 1 ELSE 0 END), 0) AS accepted_grns
                FROM goods_receipts
                WHERE receipt_date >= :fromTs AND receipt_date <= :toTs
                """;
        var grn = jdbc.queryForMap(grnSql, dateTimeParams(fromDate.atStartOfDay(), toDate.atTime(23, 59, 59)));

        String invSql = """
                SELECT COALESCE(SUM(CASE WHEN payment_status IN ('UNPAID','PARTIALLY_PAID','OVERDUE') THEN 1 ELSE 0 END), 0) AS unpaid_cnt,
                       COALESCE(SUM(CASE WHEN payment_status IN ('UNPAID','PARTIALLY_PAID','OVERDUE') THEN (total_amount - amount_paid) ELSE 0 END), 0.00) AS payables
                FROM supplier_invoices
                """;
        var inv = jdbc.queryForMap(invSql, new MapSqlParameterSource());

        return new ProcurementAggregates(
                toLong(po.get("total_pos")),
                toLong(po.get("open_pos")),
                toLong(po.get("overdue_pos")),
                nonNullMoney((BigDecimal) po.get("total_spend")),
                toLong(grn.get("total_grns")),
                toLong(grn.get("accepted_grns")),
                toLong(inv.get("unpaid_cnt")),
                nonNullMoney((BigDecimal) inv.get("payables"))
        );
    }

    public List<BreakdownItem> fetchPoStatusBreakdown(LocalDate fromDate, LocalDate toDate) {
        String sql = """
                SELECT purchase_order_status,
                       COUNT(*) AS po_count,
                       COALESCE(SUM(total_amount), 0.00) AS po_total
                FROM purchase_orders
                WHERE order_date >= :fromDate AND order_date <= :toDate
                GROUP BY purchase_order_status
                ORDER BY po_count DESC
                """;
        return jdbc.query(sql, dateParams(fromDate, toDate), (rs, rowNum) -> new BreakdownItem(
                rs.getString("purchase_order_status"),
                rs.getString("purchase_order_status"),
                rs.getLong("po_count"),
                nonNullMoney(rs.getBigDecimal("po_total"))
        ));
    }

    public List<BreakdownItem> fetchTopSupplierSpend(LocalDate fromDate, LocalDate toDate, int limit) {
        String sql = """
                SELECT s.supplier_code,
                       s.legal_name,
                       COUNT(po.purchase_order_id) AS po_count,
                       COALESCE(SUM(po.total_amount), 0.00) AS spend
                FROM purchase_orders po
                JOIN suppliers s ON s.supplier_id = po.supplier_id
                WHERE po.purchase_order_status <> 'CANCELLED'
                  AND po.order_date >= :fromDate AND po.order_date <= :toDate
                GROUP BY s.supplier_id, s.supplier_code, s.legal_name
                ORDER BY spend DESC
                LIMIT :limit
                """;
        MapSqlParameterSource params = dateParams(fromDate, toDate).addValue("limit", limit);
        return jdbc.query(sql, params, (rs, rowNum) -> new BreakdownItem(
                rs.getString("supplier_code"),
                rs.getString("legal_name"),
                rs.getLong("po_count"),
                nonNullMoney(rs.getBigDecimal("spend"))
        ));
    }

    public List<SupplierScoreItem> fetchSupplierScores(int limit) {
        String sql = """
                SELECT s.supplier_id,
                       s.supplier_code,
                       s.legal_name,
                       ROUND(AVG(sp.overall_score), 2) AS avg_overall,
                       ROUND(AVG(sp.quality_score), 2) AS avg_quality,
                       ROUND(AVG(sp.delivery_score), 2) AS avg_delivery
                FROM supplier_performance sp
                JOIN suppliers s ON s.supplier_id = sp.supplier_id
                GROUP BY s.supplier_id, s.supplier_code, s.legal_name
                ORDER BY avg_overall DESC
                LIMIT :limit
                """;
        return jdbc.query(sql, new MapSqlParameterSource("limit", limit), (rs, rowNum) -> new SupplierScoreItem(
                rs.getLong("supplier_id"),
                rs.getString("supplier_code"),
                rs.getString("legal_name"),
                nonNullMoney(rs.getBigDecimal("avg_overall")),
                nonNullMoney(rs.getBigDecimal("avg_quality")),
                nonNullMoney(rs.getBigDecimal("avg_delivery"))
        ));
    }

    public DeliveryAggregates fetchDeliveryAggregates(LocalDateTime fromTs, LocalDateTime toTs) {
        String assignSql = """
                SELECT COUNT(*) AS total_assign,
                       COALESCE(SUM(CASE WHEN assignment_status = 'DELIVERED' THEN 1 ELSE 0 END), 0) AS delivered_cnt,
                       COALESCE(SUM(CASE WHEN assignment_status IN ('ASSIGNED','ACCEPTED','PICKUP_PENDING','PICKED_UP','IN_TRANSIT','OUT_FOR_DELIVERY') THEN 1 ELSE 0 END), 0) AS pending_cnt,
                       COALESCE(SUM(CASE WHEN assignment_status = 'FAILED' THEN 1 ELSE 0 END), 0) AS failed_cnt,
                       COALESCE(SUM(CASE WHEN assignment_status NOT IN ('CANCELLED','REASSIGNED') THEN 1 ELSE 0 END), 0) AS denom_cnt
                FROM delivery_assignments
                WHERE assigned_at >= :fromTs AND assigned_at <= :toTs
                """;
        var a = jdbc.queryForMap(assignSql, dateTimeParams(fromTs, toTs));

        String attemptSql = """
                SELECT COUNT(*) AS total_attempts,
                       COALESCE(SUM(CASE WHEN attempt_status <> 'SUCCESSFUL' THEN 1 ELSE 0 END), 0) AS failed_attempts
                FROM delivery_attempts
                WHERE attempted_at >= :fromTs AND attempted_at <= :toTs
                """;
        var att = jdbc.queryForMap(attemptSql, dateTimeParams(fromTs, toTs));

        return new DeliveryAggregates(
                toLong(a.get("total_assign")),
                toLong(a.get("delivered_cnt")),
                toLong(a.get("pending_cnt")),
                toLong(a.get("failed_cnt")),
                toLong(a.get("denom_cnt")),
                toLong(att.get("total_attempts")),
                toLong(att.get("failed_attempts"))
        );
    }

    public long countPendingDeliveriesCurrent() {
        Long cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM delivery_assignments WHERE assignment_status IN ('ASSIGNED','ACCEPTED','PICKUP_PENDING','PICKED_UP','IN_TRANSIT','OUT_FOR_DELIVERY')",
                new MapSqlParameterSource(), Long.class);
        return cnt != null ? cnt : 0L;
    }

    public List<BreakdownItem> fetchDeliveryStatusDistribution(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT assignment_status, COUNT(*) AS cnt
                FROM delivery_assignments
                WHERE assigned_at >= :fromTs AND assigned_at <= :toTs
                GROUP BY assignment_status
                ORDER BY cnt DESC
                """;
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new BreakdownItem(
                rs.getString("assignment_status"),
                rs.getString("assignment_status"),
                rs.getLong("cnt"),
                BigDecimal.ZERO
        ));
    }

    public List<BreakdownItem> fetchExecutiveWorkload(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT de.employee_code,
                       de.full_name,
                       COUNT(da.delivery_assignment_id) AS assignment_cnt
                FROM delivery_executives de
                LEFT JOIN delivery_assignments da
                       ON da.delivery_executive_id = de.delivery_executive_id
                      AND da.assigned_at >= :fromTs AND da.assigned_at <= :toTs
                WHERE de.employment_status = 'ACTIVE'
                GROUP BY de.delivery_executive_id, de.employee_code, de.full_name
                ORDER BY assignment_cnt DESC
                """;
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new BreakdownItem(
                rs.getString("employee_code"),
                rs.getString("full_name"),
                rs.getLong("assignment_cnt"),
                BigDecimal.ZERO
        ));
    }

    public SupportAggregates fetchSupportAggregates(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT COUNT(*) AS total_tickets,
                       COALESCE(SUM(CASE WHEN ticket_status IN ('OPEN','ASSIGNED','IN_PROGRESS','WAITING_FOR_CUSTOMER','WAITING_FOR_INTERNAL_TEAM','REOPENED') THEN 1 ELSE 0 END), 0) AS open_tickets,
                       COALESCE(SUM(CASE WHEN ticket_status IN ('RESOLVED','CLOSED') THEN 1 ELSE 0 END), 0) AS resolved_tickets,
                       COALESCE(ROUND(AVG(CASE WHEN first_response_at IS NOT NULL THEN TIMESTAMPDIFF(MINUTE, created_at, first_response_at) END), 2), 0.00) AS avg_first_resp,
                       COALESCE(ROUND(AVG(CASE WHEN resolved_at IS NOT NULL THEN TIMESTAMPDIFF(MINUTE, created_at, resolved_at) END), 2), 0.00) AS avg_resolution
                FROM support_tickets
                WHERE created_at >= :fromTs AND created_at <= :toTs
                """;
        var t = jdbc.queryForMap(sql, dateTimeParams(fromTs, toTs));

        String slaSql = """
                SELECT COUNT(*) AS sla_evaluated,
                       COALESCE(SUM(CASE WHEN TIMESTAMPDIFF(MINUTE, st.created_at, st.resolved_at) <= sla.resolution_time_minutes THEN 1 ELSE 0 END), 0) AS sla_met
                FROM support_tickets st
                JOIN support_sla_policies sla
                  ON sla.priority_code = st.ticket_priority
                 AND sla.is_active = 1
                WHERE st.resolved_at IS NOT NULL
                  AND st.created_at >= :fromTs AND st.created_at <= :toTs
                """;
        var sla = jdbc.queryForMap(slaSql, dateTimeParams(fromTs, toTs));

        return new SupportAggregates(
                toLong(t.get("total_tickets")),
                toLong(t.get("open_tickets")),
                toLong(t.get("resolved_tickets")),
                nonNullMoney((BigDecimal) t.get("avg_first_resp")),
                nonNullMoney((BigDecimal) t.get("avg_resolution")),
                toLong(sla.get("sla_evaluated")),
                toLong(sla.get("sla_met"))
        );
    }

    public long countOpenSupportTicketsCurrent() {
        Long cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM support_tickets WHERE ticket_status IN ('OPEN','ASSIGNED','IN_PROGRESS','WAITING_FOR_CUSTOMER','WAITING_FOR_INTERNAL_TEAM','REOPENED')",
                new MapSqlParameterSource(), Long.class);
        return cnt != null ? cnt : 0L;
    }

    public List<BreakdownItem> fetchSupportStatusDistribution(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT ticket_status, COUNT(*) AS cnt
                FROM support_tickets
                WHERE created_at >= :fromTs AND created_at <= :toTs
                GROUP BY ticket_status
                ORDER BY cnt DESC
                """;
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new BreakdownItem(
                rs.getString("ticket_status"),
                rs.getString("ticket_status"),
                rs.getLong("cnt"),
                BigDecimal.ZERO
        ));
    }

    public List<BreakdownItem> fetchSupportCategoryDistribution(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT sc.category_code, sc.category_name, COUNT(st.support_ticket_id) AS cnt
                FROM support_tickets st
                JOIN support_categories sc ON sc.support_category_id = st.support_category_id
                WHERE st.created_at >= :fromTs AND st.created_at <= :toTs
                GROUP BY sc.support_category_id, sc.category_code, sc.category_name
                ORDER BY cnt DESC
                """;
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new BreakdownItem(
                rs.getString("category_code"),
                rs.getString("category_name"),
                rs.getLong("cnt"),
                BigDecimal.ZERO
        ));
    }

    public List<BreakdownItem> fetchSupportAgentWorkload(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT CAST(sa.assigned_to AS CHAR) AS agent_id,
                       u.full_name,
                       COUNT(*) AS assigned_count
                FROM support_assignments sa
                JOIN users u ON u.user_id = sa.assigned_to
                WHERE sa.assigned_at >= :fromTs AND sa.assigned_at <= :toTs
                GROUP BY sa.assigned_to, u.full_name
                ORDER BY assigned_count DESC
                """;
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new BreakdownItem(
                rs.getString("agent_id"),
                rs.getString("full_name"),
                rs.getLong("assigned_count"),
                BigDecimal.ZERO
        ));
    }

    public FinanceAggregates fetchFinanceAggregates(LocalDateTime fromTs, LocalDateTime toTs) {
        String txnSql = """
                SELECT COALESCE(SUM(CASE WHEN transaction_direction = 'INCOMING' AND transaction_status = 'SUCCESS' THEN transaction_amount ELSE 0 END), 0.00) AS incoming_amt,
                       COALESCE(SUM(CASE WHEN transaction_direction = 'OUTGOING' AND transaction_status = 'SUCCESS' THEN transaction_amount ELSE 0 END), 0.00) AS outgoing_amt
                FROM financial_transactions
                WHERE transaction_date >= :fromTs AND transaction_date <= :toTs
                """;
        var txn = jdbc.queryForMap(txnSql, dateTimeParams(fromTs, toTs));

        String expSql = """
                SELECT COALESCE(SUM(CASE WHEN expense_status = 'APPROVED' THEN total_amount ELSE 0 END), 0.00) AS approved_exp,
                       COALESCE(SUM(CASE WHEN expense_status = 'APPROVED' THEN paid_amount ELSE 0 END), 0.00) AS paid_exp
                FROM business_expenses
                WHERE expense_date >= :fromDate AND expense_date <= :toDate
                """;
        var exp = jdbc.queryForMap(expSql, dateParams(fromTs.toLocalDate(), toTs.toLocalDate()));

        BigDecimal bankBal = nonNullMoney(jdbc.queryForObject(
                "SELECT COALESCE(SUM(current_balance), 0.00) FROM bank_accounts WHERE account_status = 'ACTIVE'",
                new MapSqlParameterSource(), BigDecimal.class));
        Long openPeriods = jdbc.queryForObject(
                "SELECT COUNT(*) FROM financial_periods WHERE period_status = 'OPEN'",
                new MapSqlParameterSource(), Long.class);
        Long pendingRecon = jdbc.queryForObject(
                "SELECT COUNT(*) FROM bank_reconciliations WHERE reconciliation_status IN ('DRAFT','IN_PROGRESS','REVIEW_REQUIRED')",
                new MapSqlParameterSource(), Long.class);

        return new FinanceAggregates(
                nonNullMoney((BigDecimal) txn.get("incoming_amt")),
                nonNullMoney((BigDecimal) txn.get("outgoing_amt")),
                nonNullMoney((BigDecimal) exp.get("approved_exp")),
                nonNullMoney((BigDecimal) exp.get("paid_exp")),
                bankBal,
                openPeriods != null ? openPeriods : 0L,
                pendingRecon != null ? pendingRecon : 0L
        );
    }

    public List<BreakdownItem> fetchFinanceTransactionTypeBreakdown(LocalDateTime fromTs, LocalDateTime toTs) {
        String sql = """
                SELECT transaction_type,
                       COUNT(*) AS cnt,
                       COALESCE(SUM(transaction_amount), 0.00) AS amt
                FROM financial_transactions
                WHERE transaction_status = 'SUCCESS'
                  AND transaction_date >= :fromTs AND transaction_date <= :toTs
                GROUP BY transaction_type
                ORDER BY amt DESC
                """;
        return jdbc.query(sql, dateTimeParams(fromTs, toTs), (rs, rowNum) -> new BreakdownItem(
                rs.getString("transaction_type"),
                rs.getString("transaction_type"),
                rs.getLong("cnt"),
                nonNullMoney(rs.getBigDecimal("amt"))
        ));
    }

    public MarketingAggregates fetchMarketingAggregates(LocalDateTime fromTs, LocalDateTime toTs) {
        String campSql = """
                SELECT COUNT(*) AS total_camp,
                       COALESCE(SUM(CASE WHEN campaign_status = 'ACTIVE' THEN 1 ELSE 0 END), 0) AS active_camp,
                       COALESCE(SUM(budget), 0.00) AS total_budget,
                       COALESCE(SUM(actual_spend), 0.00) AS total_spend
                FROM marketing_campaigns
                """;
        var camp = jdbc.queryForMap(campSql, new MapSqlParameterSource());

        Long activePromos = jdbc.queryForObject(
                "SELECT COUNT(*) FROM promotions WHERE promotion_status = 'ACTIVE'",
                new MapSqlParameterSource(), Long.class);

        String couponSql = """
                SELECT COUNT(*) AS redemptions,
                       COALESCE(SUM(discount_amount), 0.00) AS discount_sum
                FROM coupon_redemptions
                WHERE redemption_status = 'APPLIED'
                  AND redeemed_at >= :fromTs AND redeemed_at <= :toTs
                """;
        var coupon = jdbc.queryForMap(couponSql, dateTimeParams(fromTs, toTs));

        return new MarketingAggregates(
                toLong(camp.get("total_camp")),
                toLong(camp.get("active_camp")),
                nonNullMoney((BigDecimal) camp.get("total_budget")),
                nonNullMoney((BigDecimal) camp.get("total_spend")),
                activePromos != null ? activePromos : 0L,
                toLong(coupon.get("redemptions")),
                nonNullMoney((BigDecimal) coupon.get("discount_sum"))
        );
    }

    public List<BreakdownItem> fetchCampaignTypeBreakdown() {
        String sql = """
                SELECT campaign_type,
                       COUNT(*) AS cnt,
                       COALESCE(SUM(actual_spend), 0.00) AS spend
                FROM marketing_campaigns
                GROUP BY campaign_type
                ORDER BY spend DESC
                """;
        return jdbc.query(sql, new MapSqlParameterSource(), (rs, rowNum) -> new BreakdownItem(
                rs.getString("campaign_type"),
                rs.getString("campaign_type"),
                rs.getLong("cnt"),
                nonNullMoney(rs.getBigDecimal("spend"))
        ));
    }

    private MapSqlParameterSource dateTimeParams(LocalDateTime fromTs, LocalDateTime toTs) {
        return new MapSqlParameterSource()
                .addValue("fromTs", Timestamp.valueOf(fromTs))
                .addValue("toTs", Timestamp.valueOf(toTs));
    }

    private MapSqlParameterSource dateParams(LocalDate fromDate, LocalDate toDate) {
        return new MapSqlParameterSource()
                .addValue("fromDate", java.sql.Date.valueOf(fromDate))
                .addValue("toDate", java.sql.Date.valueOf(toDate));
    }

    private BigDecimal nonNullMoney(BigDecimal val) {
        return val != null ? val : new BigDecimal("0.00");
    }

    private BigDecimal nonNullQty(BigDecimal val) {
        return val != null ? val : new BigDecimal("0.000");
    }

    private long toLong(Object val) {
        return val instanceof Number n ? n.longValue() : 0L;
    }
}

package com.goldenlife.backend.modules.analytics.kpi;

import com.goldenlife.backend.modules.analytics.enums.KpiCategory;
import com.goldenlife.backend.modules.analytics.enums.MeasurementUnit;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Authoritative catalog of Golden Life BI KPIs, business definitions, formulas, and source tables.
 */
@Component
public class KpiFormulaCatalog {

    public record KpiSpecification(
            String kpiCode,
            String kpiName,
            KpiCategory category,
            MeasurementUnit unit,
            String formula,
            String sourceTablesAndFields,
            String notes
    ) {
    }

    private static final List<KpiSpecification> SPECIFICATIONS = List.of(
            new KpiSpecification(
                    "GROSS_ORDER_VALUE",
                    "Gross Order Value",
                    KpiCategory.SALES,
                    MeasurementUnit.CURRENCY,
                    "SUM(orders.grand_total) WHERE order_status != 'CANCELLED'",
                    "orders(grand_total, order_status, created_at)",
                    "Represents committed order value, distinct from captured cash collections."
            ),
            new KpiSpecification(
                    "CONFIRMED_PAYMENT_COLLECTIONS",
                    "Confirmed Payment Collections",
                    KpiCategory.SALES,
                    MeasurementUnit.CURRENCY,
                    "SUM(payments.payment_amount) WHERE payment_status IN ('CAPTURED','PARTIALLY_REFUNDED','REFUNDED')",
                    "payments(payment_amount, payment_status, captured_at, initiated_at)",
                    "Measured independently from orders to avoid join-multiplied totals."
            ),
            new KpiSpecification(
                    "PROCESSED_REFUNDS",
                    "Processed Refunds",
                    KpiCategory.SALES,
                    MeasurementUnit.CURRENCY,
                    "SUM(payment_refunds.refund_amount) WHERE refund_status = 'PROCESSED'",
                    "payment_refunds(refund_amount, refund_status, processed_at)",
                    "Actual refunded cash processed back to customers."
            ),
            new KpiSpecification(
                    "NET_CASH_COLLECTED",
                    "Net Cash Collected",
                    KpiCategory.SALES,
                    MeasurementUnit.CURRENCY,
                    "Confirmed Payment Collections - Processed Refunds",
                    "payments, payment_refunds",
                    "Cash-basis net receipts; not a substitute for Finance accrual accounting."
            ),
            new KpiSpecification(
                    "AVERAGE_ORDER_VALUE",
                    "Average Order Value (AOV)",
                    KpiCategory.ORDERS,
                    MeasurementUnit.CURRENCY,
                    "Gross Order Value / COUNT(orders WHERE order_status != 'CANCELLED')",
                    "orders(grand_total, order_status)",
                    "Returns 0.00 when non-cancelled order count is zero."
            ),
            new KpiSpecification(
                    "REPEAT_CUSTOMER_RATE",
                    "Repeat Customer Rate",
                    KpiCategory.CUSTOMER,
                    MeasurementUnit.PERCENTAGE,
                    "(COUNT(users with >= 2 non-cancelled orders) / COUNT(users with >= 1 non-cancelled order)) * 100",
                    "orders(user_id, order_status)",
                    "Aggregated anonymously without exposing PII."
            ),
            new KpiSpecification(
                    "ACTIVE_MEMBERSHIPS",
                    "Active Memberships",
                    KpiCategory.MEMBERSHIP,
                    MeasurementUnit.COUNT,
                    "COUNT(customer_memberships WHERE membership_status = 'ACTIVE')",
                    "customer_memberships(membership_status, membership_plan_id)",
                    "Point-in-time active subscriber count."
            ),
            new KpiSpecification(
                    "MEMBERSHIP_REVENUE",
                    "Membership Revenue Collected",
                    KpiCategory.MEMBERSHIP,
                    MeasurementUnit.CURRENCY,
                    "SUM(membership_payments.amount) WHERE payment_status = 'SUCCESS'",
                    "membership_payments(amount, payment_status, paid_at)",
                    "Verified successful membership payments."
            ),
            new KpiSpecification(
                    "DELIVERY_COMPLETION_RATE",
                    "Delivery Completion Rate",
                    KpiCategory.DELIVERY,
                    MeasurementUnit.PERCENTAGE,
                    "(COUNT(DELIVERED assignments) / COUNT(non-CANCELLED, non-REASSIGNED assignments)) * 100",
                    "delivery_assignments(assignment_status, assigned_at)",
                    "Excludes cancelled and superseded reassigned records from denominator."
            ),
            new KpiSpecification(
                    "SUPPORT_SLA_RESOLUTION_RATE",
                    "Support Resolution SLA Compliance",
                    KpiCategory.OPERATIONS,
                    MeasurementUnit.PERCENTAGE,
                    "(COUNT(resolved tickets within policy resolution_time_minutes) / COUNT(resolved tickets with active SLA policy)) * 100",
                    "support_tickets(ticket_priority, created_at, resolved_at), support_sla_policies(priority_code, resolution_time_minutes)",
                    "Calculated only on tickets with resolved_at and matching active SLA policy."
            ),
            new KpiSpecification(
                    "FINANCE_NET_CASH_FLOW",
                    "Finance Net Cash Flow",
                    KpiCategory.FINANCE,
                    MeasurementUnit.CURRENCY,
                    "SUM(INCOMING SUCCESS financial_transactions) - SUM(OUTGOING SUCCESS financial_transactions)",
                    "financial_transactions(transaction_direction, transaction_status, transaction_amount, transaction_date)",
                    "Sourced strictly from Finance ledger tables."
            )
    );

    public List<KpiSpecification> getAllSpecifications() {
        return SPECIFICATIONS;
    }
}

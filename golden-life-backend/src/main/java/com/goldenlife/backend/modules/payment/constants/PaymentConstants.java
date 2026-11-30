package com.goldenlife.backend.modules.payment.constants;

public final class PaymentConstants {

    private PaymentConstants() {
    }

    public static final String DEFAULT_CURRENCY = "INR";
    public static final String PROVIDER_RAZORPAY = "RAZORPAY";
    public static final String PROVIDER_CASHFREE = "CASHFREE";
    public static final int MAX_PAGE_SIZE = 100;
    public static final long WEBHOOK_REPLAY_TOLERANCE_SECONDS = 300L;

    public static final String PERMISSION_FINANCE_VIEW = "FINANCE_VIEW";
    public static final String PERMISSION_FINANCE_MANAGE = "FINANCE_MANAGE";
    public static final String PERMISSION_REFUND_PROCESS = "REFUND_PROCESS";
}

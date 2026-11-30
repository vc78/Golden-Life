export interface RazorpaySuccessPayload {
  razorpay_payment_id: string;
  razorpay_order_id: string;
  razorpay_signature: string;
}

interface RazorpayOptions {
  key: string;
  amount: number;
  currency: string;
  name: string;
  description: string;
  order_id: string;
  prefill?: {
    name?: string;
    email?: string;
    contact?: string;
  };
  theme?: { color: string };
  handler: (response: RazorpaySuccessPayload) => void;
  modal?: { ondismiss?: () => void };
}

declare global {
  interface Window {
    Razorpay?: new (options: RazorpayOptions) => { open: () => void };
  }
}

export function openRazorpayCheckout(params: {
  keyId: string;
  amountInRupees: number;
  currency: string;
  providerOrderId: string;
  orderNumber: string;
  customerName?: string;
  customerEmail?: string | null;
  customerMobile?: string;
}): Promise<RazorpaySuccessPayload> {
  return new Promise((resolve, reject) => {
    if (!window.Razorpay) {
      reject(new Error('Razorpay Checkout SDK is not loaded yet. Please refresh and try again.'));
      return;
    }
    const rzp = new window.Razorpay({
      key: params.keyId,
      amount: Math.round(params.amountInRupees * 100),
      currency: params.currency || 'INR',
      name: 'Golden Life Private Limited',
      description: `Order ${params.orderNumber}`,
      order_id: params.providerOrderId,
      prefill: {
        name: params.customerName,
        email: params.customerEmail || undefined,
        contact: params.customerMobile,
      },
      theme: { color: '#134e3a' },
      handler: (response) => resolve(response),
      modal: {
        ondismiss: () => reject(new Error('Payment window was closed before completion.')),
      },
    });
    rzp.open();
  });
}

import React, { createContext, useContext, useEffect, useState } from 'react';
import { cartApi } from '../api/services';
import type { CartValidationResponse } from '../types/api';
import { useAuth } from './AuthContext';

export interface LocalCartItem {
  variantId: number;
  productId: number;
  productName: string;
  variantName: string;
  sku: string;
  unitPrice: number;
  quantity: number;
}

interface CartContextValue {
  items: LocalCartItem[];
  couponCode: string;
  validation: CartValidationResponse | null;
  validating: boolean;
  addItem: (item: Omit<LocalCartItem, 'quantity'>, qty?: number) => void;
  updateQuantity: (variantId: number, quantity: number) => void;
  removeItem: (variantId: number) => void;
  clearCart: () => void;
  setCouponCode: (code: string) => void;
  validateWithServer: (codeOverride?: string) => Promise<CartValidationResponse | null>;
}

const CartContext = createContext<CartContextValue | null>(null);
const CART_KEY = 'gl_cart_items';

export function CartProvider({ children }: { children: React.ReactNode }) {
  const { user } = useAuth();
  const [items, setItems] = useState<LocalCartItem[]>(() => {
    try {
      const raw = localStorage.getItem(CART_KEY);
      return raw ? (JSON.parse(raw) as LocalCartItem[]) : [];
    } catch {
      return [];
    }
  });
  const [couponCode, setCouponCode] = useState('');
  const [validation, setValidation] = useState<CartValidationResponse | null>(null);
  const [validating, setValidating] = useState(false);

  useEffect(() => {
    localStorage.setItem(CART_KEY, JSON.stringify(items));
  }, [items]);

  const addItem = (item: Omit<LocalCartItem, 'quantity'>, qty = 1) => {
    setItems((prev) => {
      const existing = prev.find((i) => i.variantId === item.variantId);
      if (existing) {
        return prev.map((i) => (i.variantId === item.variantId ? { ...i, quantity: i.quantity + qty } : i));
      }
      return [...prev, { ...item, quantity: qty }];
    });
  };

  const updateQuantity = (variantId: number, quantity: number) => {
    if (quantity <= 0) {
      removeItem(variantId);
      return;
    }
    setItems((prev) => prev.map((i) => (i.variantId === variantId ? { ...i, quantity } : i)));
  };

  const removeItem = (variantId: number) => {
    setItems((prev) => prev.filter((i) => i.variantId !== variantId));
  };

  const clearCart = () => {
    setItems([]);
    setCouponCode('');
    setValidation(null);
  };

  const validateWithServer = async (codeOverride?: string): Promise<CartValidationResponse | null> => {
    if (!user || items.length === 0) {
      setValidation(null);
      return null;
    }
    setValidating(true);
    try {
      const res = await cartApi.validate(
        items.map((i) => ({ variantId: i.variantId, quantity: i.quantity })),
        codeOverride !== undefined ? codeOverride : couponCode
      );
      setValidation(res);
      return res;
    } finally {
      setValidating(false);
    }
  };

  return (
    <CartContext.Provider
      value={{
        items,
        couponCode,
        validation,
        validating,
        addItem,
        updateQuantity,
        removeItem,
        clearCart,
        setCouponCode,
        validateWithServer,
      }}
    >
      {children}
    </CartContext.Provider>
  );
}

export function useCart(): CartContextValue {
  const ctx = useContext(CartContext);
  if (!ctx) throw new Error('useCart must be used inside CartProvider');
  return ctx;
}

import { z } from 'zod'

export const checkoutSchema = z.object({
  fullName: z.string().trim().min(2, 'Full name is required'),
  phone: z
    .string()
    .trim()
    .regex(/^[0-9+\-\s]{8,15}$/, 'Enter a valid contact phone number'),
  addressLine1: z.string().trim().min(5, 'Street address is required'),
  addressLine2: z.string().trim().optional(),
  city: z.string().trim().min(2, 'City is required'),
  state: z.string().trim().min(2, 'State is required'),
  postalCode: z.string().trim().min(4, 'Postal / PIN code is required'),
  notes: z.string().trim().max(500).optional(),
})

export type CheckoutFormValues = z.infer<typeof checkoutSchema>

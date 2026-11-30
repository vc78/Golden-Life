import { Link } from 'react-router-dom'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Package } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { useAuth } from '@/hooks/useAuth'
import { apiClient } from '@/services/api/client'
import { formatCurrency } from '@/utils/format'

interface CustomerOrderSummary {
  id: string
  orderNumber: string
  status: string
  payableTotal: number
  currency: string
  placedAt?: string | null
}

export function OrdersPage() {
  const { authenticated } = useAuth()
  const queryClient = useQueryClient()

  const { data: orders, isLoading } = useQuery({
    queryKey: ['orders', 'mine'],
    queryFn: async () => {
      const { data } = await apiClient.get<CustomerOrderSummary[]>('/api/orders')
      return data
    },
    enabled: authenticated,
  })

  const cancelMutation = useMutation({
    mutationFn: async (orderId: string) => {
      await apiClient.post(`/api/orders/${encodeURIComponent(orderId)}/cancel`, {
        reason: 'Cancelled by customer',
      })
    },
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['orders', 'mine'] })
    },
  })

  return (
    <div className="mx-auto max-w-5xl px-4 py-10 sm:px-6 lg:px-8 lg:py-12">
      <div className="border-b border-border pb-6">
        <h1 className="font-display text-2xl font-bold tracking-tight text-foreground sm:text-3xl">
          My Orders
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Track active shipments and review your Golden Life order history.
        </p>
      </div>

      {!authenticated ? (
        <div className="mt-8 rounded-xl border border-border bg-card p-10 text-center">
          <div className="mx-auto flex h-12 w-12 items-center justify-center rounded-full bg-accent text-primary">
            <Package className="h-6 w-6" />
          </div>
          <h2 className="mt-4 font-display text-lg font-semibold text-foreground">
            Sign in to view your orders
          </h2>
          <p className="mx-auto mt-2 max-w-md text-sm text-muted-foreground">
            Sign in to view your placed orders, invoices, and tracking updates.
          </p>
          <div className="mt-6 flex justify-center gap-3">
            <Link to="/login">
              <Button>Sign In</Button>
            </Link>
            <Link to="/shop">
              <Button variant="outline">Browse Marketplace</Button>
            </Link>
          </div>
        </div>
      ) : isLoading ? (
        <p className="mt-8 text-sm text-muted-foreground">Loading your orders...</p>
      ) : !orders || orders.length === 0 ? (
        <div className="mt-8 rounded-xl border border-border bg-card p-10 text-center">
          <Package className="mx-auto h-10 w-10 text-muted-foreground" />
          <h2 className="mt-4 font-display text-lg font-semibold text-foreground">
            No orders placed yet
          </h2>
          <Link to="/shop" className="mt-5 inline-block">
            <Button>Start Shopping</Button>
          </Link>
        </div>
      ) : (
        <div className="mt-8 space-y-4">
          {orders.map((order) => (
            <div
              key={order.id}
              className="flex flex-wrap items-center justify-between gap-4 rounded-xl border border-border bg-card p-5"
            >
              <div>
                <p className="text-sm font-bold text-foreground">{order.orderNumber}</p>
                <p className="mt-1 text-xs text-muted-foreground">
                  Status: <span className="font-semibold text-primary">{order.status}</span>
                  {order.placedAt ? ` · Placed ${new Date(order.placedAt).toLocaleDateString()}` : ''}
                </p>
              </div>
              <div className="flex items-center gap-4">
                <span className="text-sm font-bold text-foreground">
                  {formatCurrency(order.payableTotal, order.currency)}
                </span>
                {order.status !== 'CANCELLED' && order.status !== 'DELIVERED' && (
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={cancelMutation.isPending}
                    onClick={() => cancelMutation.mutate(order.id)}
                  >
                    Cancel Order
                  </Button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}

import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { ShieldCheck } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { GoldenLifeLogo } from '@/components/common/GoldenLifeLogo'
import { useAuth } from '@/hooks/useAuth'

const adminLoginSchema = z.object({
  email: z.string().trim().email('Enter a valid administrator email'),
  password: z.string().min(6, 'Password is required'),
})

type AdminLoginValues = z.infer<typeof adminLoginSchema>

export function AdminLoginPage() {
  const navigate = useNavigate()
  const { login, logout } = useAuth()
  const [errorMessage, setErrorMessage] = useState<string | null>(null)

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<AdminLoginValues>({
    resolver: zodResolver(adminLoginSchema),
  })

  async function onSubmit(values: AdminLoginValues) {
    setErrorMessage(null)
    try {
      const user = await login(values.email, values.password)
      const isAdmin = user.roles?.some((r) => r === 'ADMIN' || r === 'SUPER_ADMIN')
      if (!isAdmin) {
        await logout()
        setErrorMessage('Access denied: administrator role is required.')
        return
      }
      navigate('/admin/dashboard')
    } catch (err: unknown) {
      const apiErr = err as { message?: string }
      setErrorMessage(apiErr?.message || 'Administrator sign-in failed.')
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-surface px-4 py-12">
      <div className="w-full max-w-md rounded-2xl border border-border bg-card p-8 shadow-xs">
        <div className="flex items-center justify-between gap-2">
          <GoldenLifeLogo to="" size="sm" />
          <span className="rounded-full border border-border bg-surface px-2.5 py-0.5 text-[11px] font-semibold text-muted-foreground">
            Administration
          </span>
        </div>

        <h1 className="mt-6 font-display text-2xl font-bold text-foreground">
          Admin Console Sign In
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Authorized personnel only. Access is restricted by backend role permissions.
        </p>

        <form onSubmit={handleSubmit(onSubmit)} className="mt-6 space-y-4">
          <div>
            <label className="block text-xs font-semibold text-foreground">
              Administrator Email
            </label>
            <input
              type="email"
              {...register('email')}
              className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
            />
            {errors.email && (
              <p className="mt-1 text-xs text-destructive">{errors.email.message}</p>
            )}
          </div>

          <div>
            <label className="block text-xs font-semibold text-foreground">Password</label>
            <input
              type="password"
              {...register('password')}
              className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
            />
            {errors.password && (
              <p className="mt-1 text-xs text-destructive">{errors.password.message}</p>
            )}
          </div>

          {errorMessage && (
            <p className="rounded-md bg-destructive/10 px-3 py-2 text-xs font-medium text-destructive">
              {errorMessage}
            </p>
          )}

          <Button type="submit" size="lg" className="w-full gap-2" disabled={isSubmitting}>
            <ShieldCheck className="h-4 w-4" />
            <span>{isSubmitting ? 'Signing In...' : 'Sign In to Admin Console'}</span>
          </Button>
        </form>
      </div>
    </div>
  )
}

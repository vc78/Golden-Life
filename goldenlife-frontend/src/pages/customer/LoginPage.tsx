import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Eye, EyeOff, LogIn } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { GoldenLifeLogo } from '@/components/common/GoldenLifeLogo'
import { GoogleSignInButton } from '@/components/auth/GoogleSignInButton'
import { useToast } from '@/components/common/ToastProvider'
import { useAuth } from '@/hooks/useAuth'

const loginSchema = z.object({
  email: z.string().trim().min(3, 'Enter your email or mobile number'),
  password: z.string().min(6, 'Password must be at least 6 characters'),
})

type LoginFormValues = z.infer<typeof loginSchema>

export function LoginPage() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const redirectTarget = searchParams.get('redirect') || '/'
  const { showToast } = useToast()
  const { login } = useAuth()
  const [errorMessage, setErrorMessage] = useState<string | null>(null)
  const [showPassword, setShowPassword] = useState(false)

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
  })

  async function onSubmit(values: LoginFormValues) {
    setErrorMessage(null)
    try {
      const u = await login(values.email, values.password)
      showToast({
        title: `Welcome back, ${u.fullName}!`,
        variant: 'success',
      })
      navigate(redirectTarget)
    } catch (err: unknown) {
      const apiErr = err as { message?: string }
      setErrorMessage(apiErr?.message || 'Sign in failed. Please check your credentials.')
    }
  }

  return (
    <div className="mx-auto flex min-h-[70vh] max-w-md items-center px-4 py-12">
      <div className="w-full rounded-2xl border border-border bg-card p-8 shadow-xs">
        <GoldenLifeLogo to="" />
        <h1 className="mt-5 font-display text-2xl font-bold text-foreground">
          Sign In to GoldenLife
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Access your orders, saved addresses, membership status, and assistance requests.
        </p>

        <form onSubmit={handleSubmit(onSubmit)} className="mt-6 space-y-4">
          <div>
            <label className="block text-xs font-semibold text-foreground" htmlFor="login-id">
              Email or Mobile Number
            </label>
            <input
              id="login-id"
              type="text"
              autoComplete="username"
              {...register('email')}
              placeholder="you@example.com or 9876543210"
              className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
            />
            {errors.email && (
              <p className="mt-1 text-xs text-destructive" role="alert">
                {errors.email.message}
              </p>
            )}
          </div>

          <div>
            <div className="flex items-center justify-between">
              <label className="block text-xs font-semibold text-foreground" htmlFor="login-pw">
                Password
              </label>
              <Link
                to="/forgot-password"
                className="text-xs font-medium text-primary hover:underline"
              >
                Forgot password?
              </Link>
            </div>
            <div className="relative mt-1.5">
              <input
                id="login-pw"
                type={showPassword ? 'text' : 'password'}
                autoComplete="current-password"
                {...register('password')}
                placeholder="••••••••"
                className="h-10 w-full rounded-md border border-input bg-background px-3 pr-10 text-sm focus:border-primary focus:outline-none"
              />
              <button
                type="button"
                onClick={() => setShowPassword((prev) => !prev)}
                className="absolute right-2.5 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground"
                aria-label={showPassword ? 'Hide password' : 'Show password'}
              >
                {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
              </button>
            </div>
            {errors.password && (
              <p className="mt-1 text-xs text-destructive" role="alert">
                {errors.password.message}
              </p>
            )}
          </div>

          {errorMessage && (
            <div
              className="rounded-md bg-destructive/10 px-3 py-2 text-xs font-medium text-destructive"
              role="alert"
            >
              <p>{errorMessage}</p>
              {errorMessage.toLowerCase().includes('verification') && (
                <Link
                  to="/verify-account"
                  className="mt-1.5 inline-block font-semibold text-primary underline"
                >
                  Verify your mobile number now &rarr;
                </Link>
              )}
            </div>
          )}

          <Button type="submit" size="lg" className="w-full gap-2" disabled={isSubmitting}>
            <LogIn className="h-4 w-4" />
            <span>{isSubmitting ? 'Signing In...' : 'Sign In'}</span>
          </Button>
        </form>

        <GoogleSignInButton redirectTo={redirectTarget} onError={setErrorMessage} />

        <p className="mt-6 text-center text-xs text-muted-foreground">
          New to GoldenLife?{' '}
          <Link to="/register" className="font-semibold text-primary hover:underline">
            Create an account
          </Link>
        </p>
      </div>
    </div>
  )
}

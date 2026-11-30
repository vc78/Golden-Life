import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { CheckCircle2, Eye, EyeOff, UserPlus } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { GoogleSignInButton } from '@/components/auth/GoogleSignInButton'
import { useToast } from '@/components/common/ToastProvider'
import { useAuth } from '@/hooks/useAuth'

const registerSchema = z
  .object({
    fullName: z.string().trim().min(2, 'Full name is required'),
    email: z.string().trim().email('Enter a valid email address'),
    phone: z
      .string()
      .trim()
      .regex(/^[6-9][0-9]{9}$/, 'Enter a valid 10-digit Indian mobile number'),
    password: z.string().min(8, 'Password must be at least 8 characters'),
    confirmPassword: z.string(),
    acceptTerms: z.boolean().refine((v) => v === true, {
      message: 'You must accept the Terms of Service and Privacy Policy',
    }),
  })
  .refine((data) => data.password === data.confirmPassword, {
    message: 'Passwords do not match',
    path: ['confirmPassword'],
  })

type RegisterFormValues = z.infer<typeof registerSchema>

function getPasswordStrength(pw: string): { label: string; score: number; color: string } {
  if (!pw) return { label: '', score: 0, color: 'bg-border' }
  let score = 0
  if (pw.length >= 8) score++
  if (/[A-Z]/.test(pw) && /[a-z]/.test(pw)) score++
  if (/[0-9]/.test(pw)) score++
  if (/[^A-Za-z0-9]/.test(pw)) score++
  if (score <= 1) return { label: 'Weak', score: 1, color: 'bg-destructive' }
  if (score === 2) return { label: 'Fair', score: 2, color: 'bg-gold' }
  if (score === 3) return { label: 'Good', score: 3, color: 'bg-primary/70' }
  return { label: 'Strong', score: 4, color: 'bg-primary' }
}

export function RegisterPage() {
  const navigate = useNavigate()
  const { showToast } = useToast()
  const { register: registerUser } = useAuth()
  const [successMessage, setSuccessMessage] = useState<string | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)
  const [showPassword, setShowPassword] = useState(false)

  const {
    register,
    watch,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<RegisterFormValues>({
    resolver: zodResolver(registerSchema),
    defaultValues: { acceptTerms: false },
  })

  const passwordValue = watch('password', '')
  const strength = getPasswordStrength(passwordValue)

  async function onSubmit(values: RegisterFormValues) {
    setSuccessMessage(null)
    setErrorMessage(null)
    try {
      await registerUser({
        fullName: values.fullName,
        email: values.email,
        mobileNumber: values.phone,
        password: values.password,
      })
      showToast({
        title: `Welcome to GoldenLife, ${values.fullName}!`,
        description: 'Your account is active and you are now signed in.',
        variant: 'success',
      })
      navigate('/')
    } catch (err: unknown) {
      const apiErr = err as { message?: string }
      setErrorMessage(apiErr?.message || 'Registration failed. Please check your details.')
    }
  }

  return (
    <div className="mx-auto flex min-h-[75vh] max-w-md items-center px-4 py-12">
      <div className="w-full rounded-2xl border border-border bg-card p-8 shadow-xs">
        <div className="flex h-11 w-11 items-center justify-center rounded-xl bg-accent text-primary">
          <UserPlus className="h-5 w-5" />
        </div>
        <h1 className="mt-4 font-display text-2xl font-bold text-foreground">
          Create Your Account
        </h1>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Join GoldenLife for multi-category shopping, saved addresses, and assistance services.
        </p>

        {successMessage ? (
          <div className="mt-6 space-y-4 rounded-xl border border-primary/20 bg-accent/50 p-5">
            <div className="flex items-start gap-2.5">
              <CheckCircle2 className="mt-0.5 h-5 w-5 shrink-0 text-primary" />
              <div>
                <h2 className="text-sm font-bold text-foreground">Registration Recorded</h2>
                <p className="mt-1 text-xs leading-relaxed text-muted-foreground">
                  {successMessage}
                </p>
              </div>
            </div>
            <div className="flex flex-col gap-2">
              <Link to="/verify-account" className="block">
                <Button className="w-full">Verify Mobile Number Now</Button>
              </Link>
              <Link to="/login" className="block">
                <Button variant="outline" className="w-full">
                  Proceed to Sign In
                </Button>
              </Link>
            </div>
          </div>
        ) : (
          <form onSubmit={handleSubmit(onSubmit)} className="mt-6 space-y-4">
            <div>
              <label className="block text-xs font-semibold text-foreground" htmlFor="reg-name">
                Full Name
              </label>
              <input
                id="reg-name"
                autoComplete="name"
                {...register('fullName')}
                className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
              {errors.fullName && (
                <p className="mt-1 text-xs text-destructive" role="alert">
                  {errors.fullName.message}
                </p>
              )}
            </div>

            <div>
              <label className="block text-xs font-semibold text-foreground" htmlFor="reg-email">
                Email Address
              </label>
              <input
                id="reg-email"
                type="email"
                autoComplete="email"
                {...register('email')}
                className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
              {errors.email && (
                <p className="mt-1 text-xs text-destructive" role="alert">
                  {errors.email.message}
                </p>
              )}
            </div>

            <div>
              <label className="block text-xs font-semibold text-foreground" htmlFor="reg-phone">
                Mobile Number (10 digits)
              </label>
              <input
                id="reg-phone"
                autoComplete="tel"
                {...register('phone')}
                placeholder="9876543210"
                className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
              {errors.phone && (
                <p className="mt-1 text-xs text-destructive" role="alert">
                  {errors.phone.message}
                </p>
              )}
            </div>

            <div className="grid gap-3 sm:grid-cols-2">
              <div>
                <label className="block text-xs font-semibold text-foreground" htmlFor="reg-pw">
                  Password
                </label>
                <div className="relative mt-1.5">
                  <input
                    id="reg-pw"
                    type={showPassword ? 'text' : 'password'}
                    autoComplete="new-password"
                    {...register('password')}
                    className="h-10 w-full rounded-md border border-input bg-background px-3 pr-9 text-sm focus:border-primary focus:outline-none"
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

              <div>
                <label
                  className="block text-xs font-semibold text-foreground"
                  htmlFor="reg-cpw"
                >
                  Confirm Password
                </label>
                <input
                  id="reg-cpw"
                  type={showPassword ? 'text' : 'password'}
                  autoComplete="new-password"
                  {...register('confirmPassword')}
                  className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
                />
                {errors.confirmPassword && (
                  <p className="mt-1 text-xs text-destructive" role="alert">
                    {errors.confirmPassword.message}
                  </p>
                )}
              </div>
            </div>

            {passwordValue && (
              <div className="space-y-1">
                <div className="flex gap-1">
                  {[1, 2, 3, 4].map((idx) => (
                    <div
                      key={idx}
                      className={`h-1.5 flex-1 rounded-full ${
                        idx <= strength.score ? strength.color : 'bg-border'
                      }`}
                    />
                  ))}
                </div>
                <p className="text-[11px] text-muted-foreground">
                  Password strength: <span className="font-semibold">{strength.label}</span>
                </p>
              </div>
            )}

            <div className="flex items-start gap-2 pt-1">
              <input
                id="reg-terms"
                type="checkbox"
                {...register('acceptTerms')}
                className="mt-1 h-4 w-4 rounded border-input accent-primary"
              />
              <label htmlFor="reg-terms" className="text-xs leading-relaxed text-muted-foreground">
                I agree to the GoldenLife{' '}
                <Link to="/support#privacy" className="font-semibold text-primary hover:underline">
                  Terms of Service &amp; Privacy Policy
                </Link>
                .
              </label>
            </div>
            {errors.acceptTerms && (
              <p className="text-xs text-destructive" role="alert">
                {errors.acceptTerms.message}
              </p>
            )}

            {errorMessage && (
              <p
                className="rounded-md bg-destructive/10 px-3 py-2 text-xs font-medium text-destructive"
                role="alert"
              >
                {errorMessage}
              </p>
            )}

            <Button type="submit" size="lg" className="w-full" disabled={isSubmitting}>
              {isSubmitting ? 'Creating Account...' : 'Create Account'}
            </Button>
          </form>
        )}

        <GoogleSignInButton redirectTo="/" onError={setErrorMessage} />

        <p className="mt-6 text-center text-xs text-muted-foreground">
          Already have an account?{' '}
          <Link to="/login" className="font-semibold text-primary hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  )
}

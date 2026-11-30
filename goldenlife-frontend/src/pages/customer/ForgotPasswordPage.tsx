import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Eye, EyeOff, KeyRound, ShieldAlert } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { GoldenLifeLogo } from '@/components/common/GoldenLifeLogo'
import { authService } from '@/services/auth/authService'

const requestSchema = z.object({
  identifier: z.string().trim().min(3, 'Enter your registered email or mobile number'),
})

const resetSchema = z
  .object({
    otp: z.string().trim().min(4, 'Enter the OTP code'),
    newPassword: z.string().min(8, 'Password must be at least 8 characters'),
    confirmPassword: z.string(),
  })
  .refine((d) => d.newPassword === d.confirmPassword, {
    message: 'Passwords do not match',
    path: ['confirmPassword'],
  })

export function ForgotPasswordPage() {
  const navigate = useNavigate()
  const [step, setStep] = useState<'REQUEST' | 'RESET' | 'DONE'>('REQUEST')
  const [identifier, setIdentifier] = useState('')
  const [infoMessage, setInfoMessage] = useState<string | null>(null)
  const [providerWarning, setProviderWarning] = useState<string | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)
  const [showPassword, setShowPassword] = useState(false)

  const requestForm = useForm<z.infer<typeof requestSchema>>({
    resolver: zodResolver(requestSchema),
  })

  const resetForm = useForm<z.infer<typeof resetSchema>>({
    resolver: zodResolver(resetSchema),
  })

  async function handleRequestOtp(values: z.infer<typeof requestSchema>) {
    setErrorMessage(null)
    setInfoMessage(null)
    setProviderWarning(null)
    try {
      const res = await authService.forgotPassword(values.identifier)
      setIdentifier(values.identifier)
      setInfoMessage(
        res.message ||
          'If a matching account exists, a password recovery challenge has been initiated.',
      )
      if (!res.delivered) {
        setProviderWarning(
          'External SMS/Email OTP delivery provider is not configured in this environment. Configure an OTP gateway to dispatch live recovery codes.',
        )
      }
      setStep('RESET')
    } catch (err: unknown) {
      const apiErr = err as { message?: string }
      setErrorMessage(apiErr?.message || 'Unable to initiate password recovery.')
    }
  }

  async function handleResetPassword(values: z.infer<typeof resetSchema>) {
    setErrorMessage(null)
    try {
      const resetToken = await authService.verifyResetOtp(identifier, values.otp)
      await authService.resetPassword(resetToken, values.newPassword)
      setStep('DONE')
      setTimeout(() => navigate('/login'), 1800)
    } catch (err: unknown) {
      const apiErr = err as { message?: string }
      setErrorMessage(apiErr?.message || 'Invalid or expired OTP code.')
    }
  }

  return (
    <div className="mx-auto flex min-h-[75vh] max-w-md items-center px-4 py-12">
      <div className="w-full rounded-2xl border border-border bg-card p-8 shadow-xs">
        <GoldenLifeLogo to="" />
        <div className="mt-5 flex items-center gap-2 text-primary">
          <KeyRound className="h-5 w-5" />
          <h1 className="font-display text-2xl font-bold text-foreground">
            Reset Your Password
          </h1>
        </div>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Recover access to your GoldenLife account securely.
        </p>

        {step === 'REQUEST' && (
          <form onSubmit={requestForm.handleSubmit(handleRequestOtp)} className="mt-6 space-y-4">
            <div>
              <label className="block text-xs font-semibold text-foreground" htmlFor="recovery-id">
                Email Address or Mobile Number
              </label>
              <input
                id="recovery-id"
                type="text"
                {...requestForm.register('identifier')}
                placeholder="you@example.com or 9876543210"
                className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
              {requestForm.formState.errors.identifier && (
                <p className="mt-1 text-xs text-destructive">
                  {requestForm.formState.errors.identifier.message}
                </p>
              )}
            </div>

            {errorMessage && (
              <p className="rounded-md bg-destructive/10 px-3 py-2 text-xs font-medium text-destructive">
                {errorMessage}
              </p>
            )}

            <Button
              type="submit"
              size="lg"
              className="w-full"
              disabled={requestForm.formState.isSubmitting}
            >
              {requestForm.formState.isSubmitting ? 'Sending Recovery Request...' : 'Continue'}
            </Button>
          </form>
        )}

        {step === 'RESET' && (
          <form onSubmit={resetForm.handleSubmit(handleResetPassword)} className="mt-6 space-y-4">
            {infoMessage && (
              <p className="rounded-md bg-accent/60 px-3 py-2 text-xs font-medium text-primary">
                {infoMessage}
              </p>
            )}
            {providerWarning && (
              <div className="flex items-start gap-2 rounded-md border border-gold/40 bg-gold-soft px-3 py-2 text-xs text-foreground">
                <ShieldAlert className="mt-0.5 h-4 w-4 shrink-0 text-gold-hover" />
                <span>{providerWarning}</span>
              </div>
            )}

            <div>
              <label className="block text-xs font-semibold text-foreground" htmlFor="reset-otp">
                Verification OTP
              </label>
              <input
                id="reset-otp"
                type="text"
                {...resetForm.register('otp')}
                placeholder="Enter 6-digit OTP"
                className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
              {resetForm.formState.errors.otp && (
                <p className="mt-1 text-xs text-destructive">
                  {resetForm.formState.errors.otp.message}
                </p>
              )}
            </div>

            <div>
              <label
                className="block text-xs font-semibold text-foreground"
                htmlFor="reset-password"
              >
                New Password
              </label>
              <div className="relative mt-1.5">
                <input
                  id="reset-password"
                  type={showPassword ? 'text' : 'password'}
                  {...resetForm.register('newPassword')}
                  className="h-10 w-full rounded-md border border-input bg-background px-3 pr-10 text-sm focus:border-primary focus:outline-none"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((v) => !v)}
                  className="absolute right-2.5 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground"
                  aria-label={showPassword ? 'Hide password' : 'Show password'}
                >
                  {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                </button>
              </div>
              {resetForm.formState.errors.newPassword && (
                <p className="mt-1 text-xs text-destructive">
                  {resetForm.formState.errors.newPassword.message}
                </p>
              )}
            </div>

            <div>
              <label
                className="block text-xs font-semibold text-foreground"
                htmlFor="reset-confirm"
              >
                Confirm New Password
              </label>
              <input
                id="reset-confirm"
                type={showPassword ? 'text' : 'password'}
                {...resetForm.register('confirmPassword')}
                className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
              {resetForm.formState.errors.confirmPassword && (
                <p className="mt-1 text-xs text-destructive">
                  {resetForm.formState.errors.confirmPassword.message}
                </p>
              )}
            </div>

            {errorMessage && (
              <p className="rounded-md bg-destructive/10 px-3 py-2 text-xs font-medium text-destructive">
                {errorMessage}
              </p>
            )}

            <Button
              type="submit"
              size="lg"
              className="w-full"
              disabled={resetForm.formState.isSubmitting}
            >
              {resetForm.formState.isSubmitting ? 'Updating Password...' : 'Update Password'}
            </Button>
          </form>
        )}

        {step === 'DONE' && (
          <div className="mt-6 rounded-xl bg-accent/60 p-4 text-sm font-medium text-primary">
            Your password has been updated and all previous sessions were invalidated. Redirecting to Sign In...
          </div>
        )}

        <p className="mt-6 text-center text-xs text-muted-foreground">
          Remembered your password?{' '}
          <Link to="/login" className="font-semibold text-primary hover:underline">
            Back to Sign In
          </Link>
        </p>
      </div>
    </div>
  )
}

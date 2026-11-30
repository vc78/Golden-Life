import { useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { CheckCircle2, ShieldCheck } from 'lucide-react'
import { Button } from '@/components/ui/button'
import { GoldenLifeLogo } from '@/components/common/GoldenLifeLogo'
import { apiClient } from '@/services/api/client'

export function VerifyAccountPage() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const [mobileNumber, setMobileNumber] = useState(searchParams.get('mobile') ?? '')
  const [otp, setOtp] = useState('')
  const [step, setStep] = useState<'SEND' | 'VERIFY' | 'DONE'>('SEND')
  const [statusMessage, setStatusMessage] = useState<string | null>(null)
  const [errorMessage, setErrorMessage] = useState<string | null>(null)
  const [loading, setLoading] = useState(false)

  async function handleSendOtp(e: React.FormEvent) {
    e.preventDefault()
    setErrorMessage(null)
    setStatusMessage(null)
    setLoading(true)
    try {
      const { data } = await apiClient.post<{
        data?: { delivered?: boolean; message?: string }
      }>('/api/v1/auth/otp/send', {
        mobileNumber: mobileNumber.trim(),
        purpose: 'MOBILE_VERIFICATION',
      })
      setStatusMessage(
        data?.data?.message ||
          'OTP request processed. Enter the 6-digit verification code sent to your mobile.',
      )
      setStep('VERIFY')
    } catch (err: unknown) {
      const apiErr = err as { message?: string }
      setErrorMessage(apiErr?.message || 'Unable to send verification OTP.')
    } finally {
      setLoading(false)
    }
  }

  async function handleVerifyOtp(e: React.FormEvent) {
    e.preventDefault()
    setErrorMessage(null)
    setLoading(true)
    try {
      await apiClient.post('/api/v1/auth/verify-mobile', {
        mobileNumber: mobileNumber.trim(),
        otp: otp.trim(),
      })
      setStep('DONE')
      setTimeout(() => navigate('/login'), 1500)
    } catch (err: unknown) {
      const apiErr = err as { message?: string }
      setErrorMessage(apiErr?.message || 'Invalid or expired OTP code.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="mx-auto flex min-h-[75vh] max-w-md items-center px-4 py-12">
      <div className="w-full rounded-2xl border border-border bg-card p-8 shadow-xs">
        <GoldenLifeLogo to="" />
        <div className="mt-5 flex items-center gap-2 text-primary">
          <ShieldCheck className="h-5 w-5" />
          <h1 className="font-display text-2xl font-bold text-foreground">
            Verify Your Account
          </h1>
        </div>
        <p className="mt-1.5 text-sm text-muted-foreground">
          Verify your registered mobile number to activate your GoldenLife account.
        </p>

        {step === 'SEND' && (
          <form onSubmit={handleSendOtp} className="mt-6 space-y-4">
            <div>
              <label className="block text-xs font-semibold text-foreground" htmlFor="verify-mobile">
                Registered Mobile Number (10 digits)
              </label>
              <input
                id="verify-mobile"
                type="tel"
                required
                pattern="^[6-9][0-9]{9}$"
                value={mobileNumber}
                onChange={(e) => setMobileNumber(e.target.value)}
                placeholder="9876543210"
                className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
            </div>

            {errorMessage && (
              <p className="rounded-md bg-destructive/10 px-3 py-2 text-xs font-medium text-destructive">
                {errorMessage}
              </p>
            )}

            <Button type="submit" size="lg" className="w-full" disabled={loading}>
              {loading ? 'Sending OTP...' : 'Send Verification OTP'}
            </Button>
          </form>
        )}

        {step === 'VERIFY' && (
          <form onSubmit={handleVerifyOtp} className="mt-6 space-y-4">
            {statusMessage && (
              <p className="rounded-md bg-accent/60 px-3 py-2 text-xs font-medium text-primary">
                {statusMessage}
              </p>
            )}
            <div>
              <label className="block text-xs font-semibold text-foreground" htmlFor="verify-otp">
                Enter 6-digit OTP
              </label>
              <input
                id="verify-otp"
                type="text"
                required
                value={otp}
                onChange={(e) => setOtp(e.target.value)}
                placeholder="123456"
                className="mt-1.5 h-10 w-full rounded-md border border-input bg-background px-3 text-sm focus:border-primary focus:outline-none"
              />
            </div>

            {errorMessage && (
              <p className="rounded-md bg-destructive/10 px-3 py-2 text-xs font-medium text-destructive">
                {errorMessage}
              </p>
            )}

            <Button type="submit" size="lg" className="w-full" disabled={loading}>
              {loading ? 'Verifying...' : 'Verify & Activate Account'}
            </Button>
          </form>
        )}

        {step === 'DONE' && (
          <div className="mt-6 flex items-start gap-2.5 rounded-xl bg-accent/60 p-4 text-sm font-medium text-primary">
            <CheckCircle2 className="mt-0.5 h-5 w-5 shrink-0" />
            <span>Your account is now active! Redirecting to Sign In...</span>
          </div>
        )}

        <p className="mt-6 text-center text-xs text-muted-foreground">
          Already verified?{' '}
          <Link to="/login" className="font-semibold text-primary hover:underline">
            Sign in
          </Link>
        </p>
      </div>
    </div>
  )
}

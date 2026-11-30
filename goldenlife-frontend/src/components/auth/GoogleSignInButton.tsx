import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { authService } from '@/services/auth/authService'
import { useToast } from '@/components/common/ToastProvider'

declare global {
  interface Window {
    google?: {
      accounts?: {
        id?: {
          initialize: (cfg: {
            client_id: string
            callback: (resp: { credential?: string }) => void
          }) => void
          renderButton: (el: HTMLElement, opts: Record<string, unknown>) => void
        }
      }
    }
  }
}

export function GoogleSignInButton({
  redirectTo = '/',
  onError,
}: {
  redirectTo?: string
  onError?: (msg: string) => void
}) {
  const containerRef = useRef<HTMLDivElement | null>(null)
  const navigate = useNavigate()
  const { showToast } = useToast()
  const [loading, setLoading] = useState(false)
  const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID as string | undefined

  useEffect(() => {
    if (!clientId || !containerRef.current) return
    let cancelled = false

    const initGoogle = () => {
      if (cancelled || !window.google?.accounts?.id || !containerRef.current) return false
      window.google.accounts.id.initialize({
        client_id: clientId,
        callback: async (response) => {
          if (!response?.credential) {
            onError?.('Google authentication was cancelled.')
            return
          }
          setLoading(true)
          try {
            const user = await authService.loginWithGoogle(response.credential)
            showToast({
              title: `Welcome, ${user.fullName}!`,
              description: 'Signed in with Google.',
              variant: 'success',
            })
            navigate(redirectTo)
          } catch (err: unknown) {
            const msg =
              (err as { response?: { data?: { message?: string } } })?.response?.data?.message ||
              'Google authentication failed. Please try again.'
            onError?.(msg)
            showToast({ title: 'Google Sign-In Failed', description: msg, variant: 'error' })
          } finally {
            setLoading(false)
          }
        },
      })
      containerRef.current.innerHTML = ''
      window.google.accounts.id.renderButton(containerRef.current, {
        theme: 'outline',
        size: 'large',
        width: '100%',
        text: 'continue_with',
        shape: 'pill',
      })
      return true
    }

    if (!initGoogle()) {
      const timer = window.setInterval(() => {
        if (initGoogle()) window.clearInterval(timer)
      }, 300)
      return () => {
        cancelled = true
        window.clearInterval(timer)
      }
    }
    return () => {
      cancelled = true
    }
  }, [clientId, navigate, onError, redirectTo, showToast])

  if (!clientId) return null

  return (
    <div className="space-y-2">
      <div className="relative flex items-center py-2">
        <div className="grow border-t border-border" />
        <span className="mx-3 shrink-0 text-[11px] font-medium uppercase tracking-wider text-muted-foreground">
          Or continue with
        </span>
        <div className="grow border-t border-border" />
      </div>
      <div ref={containerRef} className="flex justify-center min-h-[42px]" />
      {loading && (
        <p className="text-center text-xs text-muted-foreground">
          Completing Google authentication…
        </p>
      )}
    </div>
  )
}

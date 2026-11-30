import { useEffect, useRef } from 'react';

interface GoogleSignInButtonProps {
  onCredential: (idToken: string) => void;
  onError?: (msg: string) => void;
}

declare global {
  interface Window {
    google?: {
      accounts: {
        id: {
          initialize: (cfg: { client_id: string; callback: (resp: { credential?: string }) => void }) => void;
          renderButton: (el: HTMLElement, opts: Record<string, unknown>) => void;
        };
      };
    };
  }
}

export function GoogleSignInButton({ onCredential, onError }: GoogleSignInButtonProps) {
  const containerRef = useRef<HTMLDivElement>(null);
  const clientId = import.meta.env.VITE_GOOGLE_CLIENT_ID;

  useEffect(() => {
    if (!clientId || !containerRef.current) return;

    const timer = window.setInterval(() => {
      if (window.google?.accounts?.id && containerRef.current) {
        window.clearInterval(timer);
        window.google.accounts.id.initialize({
          client_id: clientId,
          callback: (resp) => {
            if (resp.credential) {
              onCredential(resp.credential);
            } else {
              onError?.('Google did not return a credential token.');
            }
          },
        });
        containerRef.current.innerHTML = '';
        window.google.accounts.id.renderButton(containerRef.current, {
          theme: 'outline',
          size: 'large',
          width: '100%',
          text: 'continue_with',
        });
      }
    }, 200);

    return () => window.clearInterval(timer);
  }, [clientId, onCredential, onError]);

  if (!clientId) {
    return (
      <div className="gl-alert gl-alert-error" style={{ fontSize: '0.82rem' }}>
        Google Sign-In is disabled (`VITE_GOOGLE_CLIENT_ID` not configured).
      </div>
    );
  }

  return <div ref={containerRef} style={{ minHeight: 42, display: 'flex', justifyContent: 'center' }} />;
}

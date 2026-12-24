import { useRef, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router';
import { PATHS } from '@/config/path.config';
import { SEARCH_PARAMS_KEYS } from '@/config/app.config';
import { useAuthContext } from '@/lib/providers/auth-context-provider';

export function useSignInForm() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const { signIn } = useAuthContext();
  const submitting = useRef(false);
  const [pending, setPending] = useState(false);
  const [error, setError] = useState(null);

  async function handleSignInSubmit(event) {
    event.preventDefault();
    if (submitting.current) return;
    const fields = new FormData(event.currentTarget);
    submitting.current = true;
    setPending(true);
    setError(null);
    try {
      await signIn({
        email: fields.get('email').trim(),
        password: fields.get('password'),
        requestedRole: fields.get('requestedRole'),
      });
      const next = params.get(SEARCH_PARAMS_KEYS.NEXT_REDIRECT);
      const internal = next?.startsWith('/') && !next.startsWith('//') && !/[\\\s]/.test(next);
      navigate(internal ? next : PATHS.LANDING, { replace: true });
    } catch (failure) {
      setError(failure.message || 'Could not sign in. Please try again.');
    } finally {
      submitting.current = false;
      setPending(false);
    }
  }

  return { handleSignInSubmit, pending, error };
}

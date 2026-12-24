import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { PATHS } from '@/config/path.config';
import { Link } from 'react-router';
import { useSignInForm } from './hooks/use-sign-in-form';

export default function SignIn() {
  const { handleSignInSubmit, pending, error } = useSignInForm();

  return (
    <>
      <form onSubmit={handleSignInSubmit} className="mt-8 w-full space-y-5">
        <label className="grid gap-2 text-sm font-medium">
          Email
          <Input name="email" type="text" inputMode="email" autoComplete="username" required className="h-10" />
        </label>
        <label className="grid gap-2 text-sm font-medium">
          Password
          <Input name="password" type="password" autoComplete="current-password" required className="h-10" />
        </label>
        <label className="grid gap-2 text-sm font-medium">
          Sign in as
          <select name="requestedRole" className="h-10 w-full rounded border bg-background px-3">
            <option value="GUEST">Guest</option>
            <option value="HOTEL_OWNER">Hotel Owner</option>
            <option value="HOTEL_MANAGER">Hotel Manager</option>
          </select>
        </label>
        {error && <p role="alert" className="text-sm text-destructive">{error}</p>}
        <Button type="submit" className="h-10 w-full" disabled={pending}>
          {pending ? 'Signing in…' : 'Log in'}
        </Button>
      </form>
      <p className="mt-6 text-center text-sm">
        Don’t have an account? <Link to={PATHS.SIGN_UP} className="text-primary hover:underline">Create account</Link>
      </p>
    </>
  );
}

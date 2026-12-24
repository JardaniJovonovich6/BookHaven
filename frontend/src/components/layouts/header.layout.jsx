import { Heart } from 'lucide-react';
import { Link, NavLink } from 'react-router';
import { PATHS } from '@/config/path.config';
import { useAuthContext } from '@/lib/providers/auth-context-provider';
import AccountMenu from '../account-menu';
import BookHavenBrand from '../bookhaven-brand';

export default function Header() {
  const { authenticatedUser } = useAuthContext();
  return (
    <header className="border-b bg-background">
      <nav className="container flex min-h-17 flex-wrap items-center justify-between gap-x-4 gap-y-2 py-3" aria-label="Main navigation">
        <Link to="/" className="inline-flex" aria-label="BookHaven home">
          <BookHavenBrand />
        </Link>
        <div className="flex items-center gap-3 sm:gap-6">
          <NavLink to="/saved" className="inline-flex items-center gap-1.5 text-sm font-semibold hover:text-primary">
            <Heart size={17} /> <span>Saved</span>
          </NavLink>
          {authenticatedUser.user ? <AccountMenu user={authenticatedUser.user} /> : (
            <Link to={PATHS.SIGN_IN} className="rounded-full bg-brand px-4 py-2 text-sm font-semibold text-white hover:bg-primary">Sign in</Link>
          )}
        </div>
      </nav>
    </header>
  );
}

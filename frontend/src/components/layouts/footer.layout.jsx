import { Link } from 'react-router';

export default function Footer() {
  return (
    <footer className="border-t bg-secondary">
      <div className="container flex flex-wrap items-center justify-between gap-4 py-8 text-sm text-muted-foreground">
        <Link to="/" className="font-bold text-brand">BookHaven</Link>
        <nav className="flex flex-wrap gap-5" aria-label="Footer navigation">
          <Link to="/">Find stays</Link>
          <Link to="/saved">Saved stays</Link>
          <Link to="/me/booking-history">My bookings</Link>
        </nav>
        <p>© {new Date().getFullYear()} BookHaven</p>
      </div>
    </footer>
  );
}

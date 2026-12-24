import { ArrowUpRight, Heart, MapPin } from 'lucide-react';
import { Link } from 'react-router';
import useHotelNavigation from '../hooks/use-hotel-navigation';
import { toggleSavedStay, useSavedStays } from '@/lib/saved-stays';

const currency = new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 });

export default function HotelCard({ id, name, city, photos, amenities, price }) {
  const url = useHotelNavigation(id, city);
  const saved = useSavedStays().some((stay) => stay.id === id);
  const image = photos?.[0];

  return (
    <article className="group overflow-hidden rounded-2xl border bg-card shadow-sm transition-shadow hover:shadow-md">
      <div className="relative aspect-[16/10] overflow-hidden bg-secondary">
        <Link to={url} tabIndex={-1} aria-hidden="true">
          <img className="size-full object-cover transition-transform duration-300 group-hover:scale-105" src={image || '/assets/hero-image-1440.jpeg'} onError={(e) => { if (e.currentTarget.getAttribute('src') !== '/assets/hero-image-1440.jpeg') e.currentTarget.src = '/assets/hero-image-1440.jpeg'; }} alt="" loading="lazy" />
        </Link>
        <button type="button" aria-pressed={saved} aria-label={`Save ${name}`} onClick={() => toggleSavedStay({ id, name, city, photos, amenities })} className="absolute right-3 top-3 grid size-10 place-items-center rounded-full bg-white text-brand shadow-sm hover:text-rose-700">
          <Heart size={19} className={saved ? 'fill-rose-600 text-rose-600' : ''} />
        </button>
      </div>
      <div className="space-y-3 p-5">
        <p className="flex items-center gap-1.5 text-xs font-semibold text-primary"><MapPin size={14} /> {city}</p>
        <h2 className="font-display text-2xl leading-tight text-brand">{name}</h2>
        <ul className="flex flex-wrap gap-1.5">{(amenities ?? []).slice(0, 3).map((amenity) => (
          <li className="rounded-full bg-secondary px-2.5 py-1 text-xs text-muted-foreground" key={amenity}>{amenity}</li>
        ))}</ul>
        <div className="flex flex-wrap items-center justify-between gap-3 border-t pt-4">
          {price != null ? <p><strong>{currency.format(price)}</strong> <span className="text-xs text-muted-foreground">avg. per night</span></p> : <p className="text-sm text-muted-foreground">Check current rates</p>}
          <Link to={url} className="inline-flex items-center gap-1 text-sm font-bold text-primary hover:underline" aria-label={`View rooms at ${name}`}>View rooms <ArrowUpRight size={15} /></Link>
        </div>
      </div>
    </article>
  );
}

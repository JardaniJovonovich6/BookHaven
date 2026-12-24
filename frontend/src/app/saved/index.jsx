import { Heart } from 'lucide-react';
import { Link } from 'react-router';
import HotelCard from '../search/hotels/components/hotel-card';
import { useSavedStays } from '@/lib/saved-stays';

export default function SavedStays() {
  const stays = useSavedStays();
  return (
    <section className="container min-h-[55vh] py-12">
      <h1 className="font-display text-5xl text-brand">Saved stays</h1>
      <p className="mb-8 mt-3 text-muted-foreground">Your shortlist is saved in this browser.</p>
      {stays.length ? (
        <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">{stays.map((stay) => <HotelCard key={stay.id} {...stay} />)}</div>
      ) : (
        <div className="rounded-2xl border border-dashed bg-secondary p-8 text-center sm:p-14">
          <Heart className="mx-auto mb-4 text-primary" />
          <h2 className="text-xl font-bold">Your shortlist is empty</h2>
          <p className="mb-5 mt-2 text-muted-foreground">Tap the heart on any search result to save it here.</p>
          <Link to="/" className="inline-block rounded-full bg-primary px-5 py-2.5 font-semibold text-white">Explore destinations</Link>
        </div>
      )}
    </section>
  );
}

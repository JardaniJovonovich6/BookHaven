import { Heart, MapPin } from 'lucide-react';
import { Link, useParams, useSearchParams } from 'react-router';
import PropertyViewCarousel from './property-view-carousel';
import HotelRoomPicker from './hotel-rooms-picker';
import useGetHotelInfo from './hooks/use-get-hotel-details';
import { LoadingSpinner } from '@/components/ui/loader';
import { toggleSavedStay, useSavedStays } from '@/lib/saved-stays';
import dayjs from 'dayjs';
import { defaultStayDates } from '@/lib/stay-search';

export default function HotelDetails() {
  const { id } = useParams();
  const [params] = useSearchParams();
  const { data, pending, error, retry } = useGetHotelInfo();
  const saved = useSavedStays().some((stay) => stay.id === Number(id));

  if (pending) return <LoadingSpinner containerClassName="min-h-[50vh]" />;
  if (error || !data?.hotel) return (
    <section className="container min-h-[50vh] py-10">
      <h1 className="font-display text-3xl text-brand">Couldn’t load this property</h1>
      <p role="alert" className="mt-2 text-muted-foreground">{error?.message || 'Search for a destination and choose new dates.'}</p>
      <div className="mt-4 flex gap-5 text-sm font-semibold text-primary">
        <button onClick={retry} className="underline">Try again</button>
        <Link to="/" className="underline">Explore destinations</Link>
      </div>
    </section>
  );

  const { hotel, rooms } = data;
  const available = (rooms ?? []).filter((room) => room.price != null);
  const selected = available.find((room) => room.id === Number(params.get('selected_rcid'))) ?? available[0];
  const dates = new URLSearchParams(params);
  const defaults = defaultStayDates();
  if (!dates.get('startDate')) dates.set('startDate', defaults.startDate);
  if (!dates.get('endDate')) dates.set('endDate', defaults.endDate);
  if (!dates.get('roomsCount')) dates.set('roomsCount', '1');
  if (selected) dates.set('selected_rcid', selected.id);
  const roomCount = Number(params.get('roomsCount')) || 1;
  const nights = dayjs(dates.get('endDate')).diff(dayjs(dates.get('startDate')), 'day');
  const total = selected ? selected.price * roomCount * nights : 0;

  return (
    <section className="container py-8 sm:py-12">
      {params.get('city') && <Link to={`/search?${params}`} className="text-sm font-semibold text-primary hover:underline">← Back to results</Link>}
      <div className="mb-6 mt-3 flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="font-display text-4xl text-brand sm:text-5xl">{hotel.name}</h1>
          <p className="mt-2 flex items-center gap-1.5 text-sm text-muted-foreground"><MapPin size={16} /> {hotel.contactInfo?.address || hotel.city}</p>
        </div>
        <button aria-pressed={saved} onClick={() => toggleSavedStay({ id: Number(id), name: hotel.name, city: hotel.city, photos: hotel.photos, amenities: hotel.amenities })} className="inline-flex items-center gap-2 rounded-full border px-4 py-2 text-sm font-semibold text-brand"><Heart size={17} className={saved ? 'fill-rose-600 text-rose-600' : ''} /> {saved ? 'Saved' : 'Save stay'}</button>
      </div>
      <PropertyViewCarousel images={hotel.photos?.length ? hotel.photos : ['/assets/hero-image-1440.jpeg']} />
      <div className="mt-8 grid gap-8 lg:grid-cols-[minmax(0,1fr)_310px]">
        <div className="space-y-7">
          {!!hotel.amenities?.length && <section><h2 className="mb-3 font-display text-2xl text-brand">Amenities</h2><ul className="flex flex-wrap gap-2">{hotel.amenities.map((amenity) => <li key={amenity} className="rounded-full bg-secondary px-3 py-1.5 text-sm">{amenity}</li>)}</ul></section>}
          <HotelRoomPicker rooms={available} selectedRoomId={selected?.id} />
        </div>
        {selected && <aside className="h-fit space-y-3 rounded-2xl border bg-secondary p-5 lg:sticky lg:top-6">
          <h2 className="font-display text-2xl text-brand">Your stay</h2>
          <p className="text-sm">{selected.type} · {roomCount} {roomCount === 1 ? 'room' : 'rooms'} · {nights} {nights === 1 ? 'night' : 'nights'}</p>
          <p className="text-xs text-muted-foreground">Estimated total for the selected dates</p>
          <p className="text-2xl font-bold">{new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(total)}</p>
          <Link to={`/hotels/${id}/checkout?${dates}`} className="block rounded-xl bg-primary px-4 py-3 text-center font-bold text-white hover:bg-brand">Continue to checkout</Link>
        </aside>}
      </div>
    </section>
  );
}

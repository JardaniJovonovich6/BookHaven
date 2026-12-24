import { Link, useSearchParams } from 'react-router';
import HotelCard from './hotels/components/hotel-card';
import PaginationFilter from './filter/components/pagination-filter';
import useGetHotels from './hotels/hooks/use-get-hotels';
import { SEARCH_RESULT_PAGE_LIMIT } from '@/config/app.config';
import { destinationUrl } from '@/lib/stay-search';

export default function SearchPage() {
  const [params] = useSearchParams();
  const valid = Boolean(params.get('city') && params.get('startDate') && params.get('endDate') > params.get('startDate'));
  const { data, pending, error, city, retry } = useGetHotels(valid);
  const hotels = data?.content ?? [];
  const total = data?.page?.totalElements ?? data?.totalElements ?? 0;

  return (
    <section className="container min-h-[55vh] py-8 sm:py-12">
      <Link to="/" className="text-sm font-semibold text-primary hover:underline">← Explore destinations</Link>
      <h1 className="mt-3 font-display text-4xl text-brand sm:text-5xl">{city ? `Stays in ${city}` : 'Find a stay'}</h1>
      {valid && !pending && !error && <p className="mt-3 text-muted-foreground">{total} {total === 1 ? 'property' : 'properties'} available for your dates</p>}
      <div className="mt-7">
        {!valid ? <p className="rounded-2xl border bg-secondary p-6">Choose a destination and your stay dates to get started.</p> :
          pending ? <div role="status" className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3"><span className="sr-only">Searching for stays</span>{[1, 2, 3].map((i) => <div key={i} className="h-64 animate-pulse rounded-2xl bg-secondary" />)}</div> :
          error ? <div role="alert" className="rounded-2xl border bg-secondary p-6"><h2 className="font-bold">We couldn’t load these stays</h2><p className="mt-1 text-sm text-muted-foreground">{error.message}</p><button className="mt-4 font-semibold text-primary underline" onClick={retry}>Try again</button></div> :
          hotels.length === 0 ? <div className="rounded-2xl border bg-secondary p-6"><h2 className="font-bold">No available rooms for this search</h2><p className="mt-1 text-muted-foreground">Try different dates or fewer rooms.</p><div className="mt-4 flex flex-wrap gap-4">{['New Delhi', 'Mumbai', 'Bengaluru'].map((name) => <Link className="font-semibold text-primary underline" key={name} to={destinationUrl(name)}>{name}</Link>)}</div></div> :
          <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-3">{hotels.map((hotel) => <HotelCard key={hotel.id} {...hotel} />)}</div>}
      </div>
      {!pending && total > SEARCH_RESULT_PAGE_LIMIT && <div className="mt-8"><PaginationFilter totalEntries={total} limit={SEARCH_RESULT_PAGE_LIMIT} /></div>}
    </section>
  );
}

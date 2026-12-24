import { ArrowUpRight } from 'lucide-react';
import { Link } from 'react-router';
import { destinationCities, destinationUrl } from '@/lib/stay-search';

const featured = [
  ['New Delhi', 'delhi.jpg'],
  ['Mumbai', 'mumbai.jpg'],
  ['Bengaluru', 'bangalore.jpg'],
  ['Chennai', 'chennai.jpg'],
  ['Hyderabad', 'hyderabad.jpg'],
];

export default function TrendingDestination() {
  return (
    <section className="container my-14 sm:my-20">
      <h2 className="font-display text-4xl text-brand">Explore by city</h2>
      <p className="mt-2 text-muted-foreground">Pick a destination to see rooms and rates for tomorrow night.</p>
      <div className="mt-7 grid auto-rows-[200px] grid-cols-2 gap-3 sm:grid-cols-3 sm:gap-4">
        {featured.map(([city, image], index) => (
          <Link key={city} to={destinationUrl(city)} className={`group relative isolate overflow-hidden rounded-2xl ${index === 0 ? 'col-span-2 sm:row-span-2' : ''}`}>
            <img className="absolute inset-0 -z-20 size-full object-cover transition-transform duration-300 group-hover:scale-105" src={`/assets/${image}`} alt="" loading="lazy" />
            <div className="absolute inset-0 -z-10 bg-gradient-to-t from-black/85 via-black/15 to-transparent" />
            <div className="absolute inset-x-0 bottom-0 flex items-center justify-between gap-2 p-3 text-white sm:p-5">
              <h3 className="font-display text-xl sm:text-3xl">{city}</h3>
              <ArrowUpRight size={18} />
            </div>
          </Link>
        ))}
      </div>
      <div className="mt-8 flex flex-wrap gap-2">
        {destinationCities.filter((city) => !featured.some(([name]) => name === city)).map((city) => (
          <Link key={city} to={destinationUrl(city)} className="rounded-full border bg-card px-4 py-2 text-sm hover:border-primary hover:text-primary">{city}</Link>
        ))}
      </div>
    </section>
  );
}

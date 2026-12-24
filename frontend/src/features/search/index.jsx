import { CalendarDays, MapPin, Search as SearchIcon } from 'lucide-react';
import { useSearchParams, useNavigate } from 'react-router';
import { defaultStayDates, destinationCities, normalizeCity } from '@/lib/stay-search';
import dayjs from 'dayjs';

export default function Search() {
  const [params] = useSearchParams();
  return <SearchForm key={params.toString()} params={params} />;
}

function SearchForm({ params }) {
  const navigate = useNavigate();
  const dates = defaultStayDates();

  function submit(event) {
    event.preventDefault();
    const fields = event.currentTarget.elements;
    const city = normalizeCity(fields.city.value);
    if (!city) {
      fields.city.setCustomValidity('Enter a destination.');
      fields.city.reportValidity();
      return;
    }
    if (fields.endDate.value <= fields.startDate.value) {
      fields.endDate.setCustomValidity('Check-out must be after check-in.');
      fields.endDate.reportValidity();
      return;
    }
    navigate('/search?' + new URLSearchParams({
      city, startDate: fields.startDate.value, endDate: fields.endDate.value, roomsCount: fields.roomsCount.value,
    }));
  }

  return (
    <section id="stay-search" className="container relative z-10 scroll-mt-4" aria-label="Find a stay">
      <form onSubmit={submit} className="grid grid-cols-2 gap-3 rounded-2xl border bg-card p-3 shadow-xl shadow-[#102b24]/10 sm:grid-cols-[1.6fr_1fr_1fr_.7fr_auto] sm:items-stretch sm:p-4">
        <label className="stay-field col-span-2 sm:col-span-1">
          <span><MapPin size={14} /> Destination</span>
          <input name="city" list="bookhaven-cities" autoComplete="off" placeholder="Where to?" required defaultValue={params.get('city') || ''} onChange={(e) => e.target.setCustomValidity('')} />
          <datalist id="bookhaven-cities">{destinationCities.map((city) => <option key={city} value={city} />)}</datalist>
        </label>
        <label className="stay-field">
          <span><CalendarDays size={14} /> Check-in</span>
          <input name="startDate" type="date" required min={dayjs().format('YYYY-MM-DD')} defaultValue={params.get('startDate') || dates.startDate} onChange={(event) => {
            const checkout = event.target.form.elements.endDate;
            checkout.setCustomValidity('');
            if (event.target.value && checkout.value <= event.target.value) {
              checkout.value = dayjs(event.target.value).add(1, 'day').format('YYYY-MM-DD');
            }
          }} />
        </label>
        <label className="stay-field">
          <span><CalendarDays size={14} /> Check-out</span>
          <input name="endDate" type="date" required min={dates.startDate} defaultValue={params.get('endDate') || dates.endDate} onChange={(e) => e.target.setCustomValidity('')} />
        </label>
        <label className="stay-field">
          <span>Rooms</span>
          <select name="roomsCount" defaultValue={params.get('roomsCount') || '1'}>
            {Array.from({ length: 10 }, (_, i) => <option key={i + 1} value={i + 1}>{i + 1}</option>)}
          </select>
        </label>
        <button className="flex items-center justify-center gap-2 rounded-xl bg-primary px-4 py-3 text-sm font-bold text-white hover:bg-brand" type="submit"><SearchIcon size={17} /> Search</button>
      </form>
    </section>
  );
}

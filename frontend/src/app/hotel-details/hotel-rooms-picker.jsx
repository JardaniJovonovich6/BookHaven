import { useSearchParams } from 'react-router';

export default function HotelRoomPicker({ rooms, selectedRoomId }) {
  const [, setParams] = useSearchParams();
  return (
    <section className="space-y-4">
      <h2 className="font-display text-3xl text-brand">Choose your room</h2>
      {!rooms.length && <p className="rounded-xl border bg-secondary p-4">No rooms match these dates and room count. Try updating your search.</p>}
      {rooms.map(({ id, type, amenities, price, photos }) => (
        <article key={id} className="grid gap-4 rounded-2xl border bg-card p-4 sm:grid-cols-[150px_1fr]">
          <img src={photos?.[0] || '/assets/hero-image-1440.jpeg'} alt="" className="h-28 w-full rounded-xl object-cover sm:h-full" loading="lazy" />
          <div className="space-y-3">
            <h3 className="text-lg font-bold text-brand">{type}</h3>
            {!!amenities?.length && <p className="text-sm text-muted-foreground">{amenities.join(' · ')}</p>}
            <div className="flex flex-wrap items-center justify-between gap-3">
              <p><strong>{new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(price)}</strong> <span className="text-xs text-muted-foreground">avg. per night</span></p>
              <button type="button" aria-pressed={id === selectedRoomId} className="rounded-full border border-primary px-4 py-2 text-sm font-semibold text-primary aria-pressed:bg-primary aria-pressed:text-white" onClick={() => setParams((current) => {
                const next = new URLSearchParams(current);
                next.set('selected_rcid', id);
                return next;
              }, { replace: true })}>{id === selectedRoomId ? 'Selected' : 'Select room'}</button>
            </div>
          </div>
        </article>
      ))}
    </section>
  );
}

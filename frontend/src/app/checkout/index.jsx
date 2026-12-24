import { useState } from 'react';
import { Link, useParams, useSearchParams } from 'react-router';
import useInitCheckout from './hooks/use-init-checkout';
import BookingDetails from './booking-details';
import InitiatePaymentsButton from './init-payments-button';
import { Button } from '@/components/ui/button';

export default function CheckoutPage() {
  const { id } = useParams();
  const [params] = useSearchParams();
  return <Checkout key={id + params.toString()} backUrl={`/hotels/${id}?${params}`} />;
}

function Checkout({ backUrl }) {
  const { data, pending, error, valid, checkInDate, checkOutDate, roomsCount, reserve } = useInitCheckout();
  const [guests, setGuests] = useState([]);

  return (
    <section className="container py-10 sm:py-14">
      <div className="mx-auto max-w-2xl">
        <Link to={backUrl} className="text-sm font-semibold text-primary hover:underline">← Back to rooms</Link>
        <h1 className="my-5 font-display text-4xl text-brand">Booking checkout</h1>
        <div className="space-y-5 rounded-2xl border bg-card p-4 shadow-sm sm:p-6">
          {!data ? (
            <>
              <h2 className="text-xl font-bold">Reserve your room</h2>
              {valid ? <p className="text-muted-foreground">{checkInDate} to {checkOutDate} · {roomsCount} {roomsCount === 1 ? 'room' : 'rooms'}</p> : <p role="alert">Choose a room and valid stay dates to continue.</p>}
              {error && <p role="alert" className="text-destructive">{error}</p>}
              <Button disabled={!valid || pending} onClick={reserve}>{pending ? 'Reserving…' : 'Reserve and add guests'}</Button>
            </>
          ) : (
            <>
              <BookingDetails booking={data} guests={guests} setGuests={setGuests} />
              {guests.length === 0 && <p className="px-4 text-sm text-muted-foreground">Add at least one guest to continue to payment.</p>}
              <InitiatePaymentsButton id={data.id} disabled={guests.length === 0} />
            </>
          )}
        </div>
      </div>
    </section>
  );
}

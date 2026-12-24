import { Separator } from '@/components/ui/separator';
import dayjs from 'dayjs';
import CheckoutGuests from './guests/checkout-guests';

export default function BookingDetails({ booking, guests, setGuests }) {
  return (
    <section className="space-y-5">
      <div className="flex items-center gap-4">
        <img width={128} height={88} src={booking.hotel?.photos?.[0] || '/assets/hero-image-1440.jpeg'} alt="" className="h-22 w-32 rounded-xl object-cover" />
        <div>
          <h2 className="text-lg font-semibold">{booking.hotel?.name}</h2>
          <p className="text-sm text-muted-foreground">{booking.hotel?.contactInfo?.address || booking.hotel?.city}</p>
          <p className="mt-1 text-sm">{booking.room?.type} · {booking.roomsCount} {booking.roomsCount === 1 ? 'room' : 'rooms'}</p>
        </div>
      </div>
      <dl className="grid grid-cols-2 gap-4 rounded-xl bg-secondary p-4">
        <div><dt className="text-sm text-muted-foreground">Check-in</dt><dd className="font-semibold">{dayjs(booking.checkInDate).format('ddd, D MMM YYYY')}</dd></div>
        <div><dt className="text-sm text-muted-foreground">Check-out</dt><dd className="font-semibold">{dayjs(booking.checkOutDate).format('ddd, D MMM YYYY')}</dd></div>
      </dl>
      <CheckoutGuests bookingGuests={guests} setBookingGuests={setGuests} bookingId={booking.id} />
      <Separator />
      <div className="flex items-center justify-between">
        <span className="font-medium">Booking total</span>
        <strong>{new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(booking.amount)}</strong>
      </div>
    </section>
  );
}

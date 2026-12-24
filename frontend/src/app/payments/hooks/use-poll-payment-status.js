import { useEffect, useState } from 'react';
import { useParams } from 'react-router';
import API_CONFIG from '@/config/api.config';
import { BOOKING_STATUS } from '@/config/payment.config';
import axiosInstance from '@/lib/axios-instance';

const terminal = new Set([BOOKING_STATUS.CONFIRMED, BOOKING_STATUS.CANCELLED, BOOKING_STATUS.EXPIRED]);

export default function usePollPaymentStatus() {
  const { bookingId } = useParams();
  const [result, setResult] = useState(null);

  useEffect(() => {
    const controller = new AbortController();
    let timer;
    let attempts = 0;

    async function poll() {
      attempts++;
      try {
        const { data } = await axiosInstance.get(API_CONFIG.BOOKING.STATUS_BOOKING.URL(bookingId), { signal: controller.signal });
        if (controller.signal.aborted) return;
        if (terminal.has(data.bookingStatus)) {
          setResult({ bookingId, status: data.bookingStatus });
          return;
        }
      } catch {
        if (controller.signal.aborted) return;
      }
      if (attempts < 20) timer = setTimeout(poll, 5000);
      else setResult({ bookingId, status: BOOKING_STATUS.ERROR });
    }

    poll();
    return () => {
      controller.abort();
      clearTimeout(timer);
    };
  }, [bookingId]);

  return { paymentStatus: result?.bookingId === bookingId ? result.status : BOOKING_STATUS.PROCESSING };
}

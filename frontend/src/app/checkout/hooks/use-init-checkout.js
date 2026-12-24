import API_CONFIG from '@/config/api.config';
import useMutation from '@/lib/hooks/useMutation';
import { useParams, useSearchParams } from 'react-router';

export default function useInitCheckout() {
  const { id } = useParams();
  const [params] = useSearchParams();
  const { data, pending, error, mutate } = useMutation(API_CONFIG.BOOKING.INIT_BOOKING.URL, 'POST');
  const checkInDate = params.get('startDate');
  const checkOutDate = params.get('endDate');
  const roomId = Number(params.get('selected_rcid'));
  const roomsCount = Number(params.get('roomsCount'));
  const valid = checkInDate && checkOutDate > checkInDate && roomId > 0 && roomsCount >= 1 && roomsCount <= 10;

  return {
    data, pending, error, valid, checkInDate, checkOutDate, roomsCount,
    reserve: () => mutate({ hotelId: Number(id), roomId, checkInDate, checkOutDate, roomsCount }),
  };
}

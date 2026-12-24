import { useSearchParams } from 'react-router';
import { defaultStayDates } from '@/lib/stay-search';

export default function useHotelNavigation(id, city) {
  const [searchParams] = useSearchParams();
  const dates = defaultStayDates();
  const params = new URLSearchParams({
    city: searchParams.get('city') || city || '',
    startDate: searchParams.get('startDate') || dates.startDate,
    endDate: searchParams.get('endDate') || dates.endDate,
    roomsCount: searchParams.get('roomsCount') || '1',
  });
  return `/hotels/${id}?${params}`;
}

import API_CONFIG from '@/config/api.config';
import useQuery from '@/lib/hooks/useQuery';
import { defaultStayDates } from '@/lib/stay-search';
import { useParams, useSearchParams } from 'react-router';

export default function useGetHotelInfo() {
  const { id } = useParams();
  const [params] = useSearchParams();
  const defaults = defaultStayDates();
  const { refetchQuery, ...query } = useQuery({
    url: API_CONFIG.HOTEL.HOTEL_INFO.URL(id),
    options: { params: {
      startDate: params.get('startDate') || defaults.startDate,
      endDate: params.get('endDate') || defaults.endDate,
      roomsCount: params.get('roomsCount') || '1',
    } },
  });
  return { ...query, retry: refetchQuery };
}

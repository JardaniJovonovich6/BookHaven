import dayjs from 'dayjs';

export const destinationCities = [
  'Ahmedabad', 'Agartala', 'Aizawl', 'Amritsar', 'Bengaluru', 'Bhopal', 'Bhubaneswar',
  'Chennai', 'Dehradun', 'Gangtok', 'Gurugram', 'Guwahati', 'Hyderabad', 'Imphal',
  'Itanagar', 'Jaipur', 'Kochi', 'Kohima', 'Kolkata', 'Lucknow', 'Mumbai', 'New Delhi',
  'Panaji', 'Patna', 'Raipur', 'Ranchi', 'Shillong', 'Shimla', 'Visakhapatnam',
];

export function normalizeCity(value) {
  const city = value.trim();
  const aliases = { bangalore: 'Bengaluru', delhi: 'New Delhi', goa: 'Panaji', gurgaon: 'Gurugram' };
  const key = city.toLowerCase();
  if (Object.hasOwn(aliases, key)) return aliases[key];
  return destinationCities.find((item) => item.toLowerCase() === key) ?? city;
}

export function defaultStayDates() {
  return {
    startDate: dayjs().add(1, 'day').format('YYYY-MM-DD'),
    endDate: dayjs().add(2, 'day').format('YYYY-MM-DD'),
  };
}

export function destinationUrl(city) {
  return '/search?' + new URLSearchParams({ city, ...defaultStayDates(), roomsCount: '1' });
}

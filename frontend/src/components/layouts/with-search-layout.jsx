import Search from '@/features/search';
import { Outlet } from 'react-router';

export default function WithSearchLayout() {
  return (
    <>
      <div className="border-b bg-secondary py-5"><Search /></div>
      <Outlet />
    </>
  );
}

import { SEARCH_PARAMS_KEYS } from '@/config/app.config';
import { clsx } from 'clsx';
import { twMerge } from 'tailwind-merge';

export function cn(...inputs) {
  return twMerge(clsx(inputs));
}

export function getAssetPath(name) {
  return `/assets/${name}`;
}

export const getEncodedRedirectUrl = (next) => {
  return `${SEARCH_PARAMS_KEYS.NEXT_REDIRECT}=${encodeURIComponent(
    next || '/'
  )}`;
};

export function getDefaultProfile(initials) {
  return `https://api.dicebear.com/9.x/initials/svg?seed=${initials}`;
}

export const isAdmin = (user) =>
  user?.roles?.includes('HOTEL_MANAGER') || user?.roles?.includes('HOTEL_OWNER');

export const getPrimaryRoleLabel = (user) => {
  if (user?.roles?.includes('HOTEL_MANAGER')) return 'Platform Manager';
  if (user?.roles?.includes('HOTEL_OWNER')) return 'Hotel Owner';
  return 'Guest';
};

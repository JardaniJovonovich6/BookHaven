import { useSyncExternalStore } from 'react';

const storageKey = 'bookhaven:saved-stays';
const changes = new EventTarget();
const empty = [];
let snapshot = empty;

function read() {
  try {
    const stored = JSON.parse(localStorage.getItem(storageKey) ?? '[]');
    return Array.isArray(stored) ? stored : empty;
  } catch {
    return empty;
  }
}

snapshot = read();
window.addEventListener('storage', (event) => {
  if (event.key === storageKey || event.key === null) {
    snapshot = read();
    changes.dispatchEvent(new Event('change'));
  }
});

function subscribe(listener) {
  changes.addEventListener('change', listener);
  return () => changes.removeEventListener('change', listener);
}

export function useSavedStays() {
  return useSyncExternalStore(subscribe, () => snapshot);
}

export function toggleSavedStay(stay) {
  snapshot = snapshot.some((item) => item.id === stay.id)
    ? snapshot.filter((item) => item.id !== stay.id)
    : [...snapshot, stay];
  try {
    localStorage.setItem(storageKey, JSON.stringify(snapshot));
  } catch {
    // Keep the shortlist usable in this tab when browser storage is unavailable.
  }
  changes.dispatchEvent(new Event('change'));
}

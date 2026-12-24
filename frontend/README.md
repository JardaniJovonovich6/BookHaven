# BookHaven frontend

React and Vite power the BookHaven web app. It uses React Router, Tailwind CSS, Radix UI components, React Hook Form and Axios.

## Run and build

```powershell
npm ci
npm run dev
npm run build
```

Start the Spring Boot API first. Vite proxies `/api/v1` to `http://localhost:8080` in development. Set `BOOKHAVEN_API_PROXY_TARGET` to change the upstream address. Production builds use `VITE_SERVER_BASE_URL` when set and otherwise call `/api/v1` on the same origin. See [deployment and Stripe setup](../README.md#build-test-and-deploy).

## Web app features

- Home, availability search, hotel galleries and room selection.
- Saved stays in browser storage.
- Role-aware sign-in and registration, with a return to checkout after guest sign-in.
- Booking checkout, traveler selection, Stripe Checkout handoff and payment status.
- Guest profile, traveler management and booking history.
- Owner and manager dashboards for hotels, rooms, inventory and bookings. Room editing is currently a placeholder.

## Source layout

| Path | Responsibility |
| --- | --- |
| `src/app/` | Public, account, checkout and admin routes |
| `src/features/` | Shared search and traveler flows |
| `src/components/` | Layouts, brand and reusable controls |
| `src/config/` and `src/lib/` | Route definitions, API client, auth providers and utilities |
| `public/assets/` | BookHaven mark and catalog imagery |

Run `npm run lint` for static checks. The existing frontend includes React prop validation, unused-variable and hook lint findings.

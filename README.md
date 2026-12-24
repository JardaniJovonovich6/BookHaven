# BookHaven

BookHaven is a hotel booking application with a React web app, a Spring Boot API, PostgreSQL, and Stripe Checkout.

## What you can do

| Role | Capabilities |
| --- | --- |
| Guest | Search by destination, travel dates and room count. View hotel photos and amenities, compare room options, save stays, book rooms, and manage your profile, travelers and booking history. |
| Hotel Owner | Create hotels and manage the rooms, bookings and inventory for properties linked to your account. |
| Hotel Manager | Use the same dashboard to manage hotels and inventory across the platform. |

The sign-in form lets you choose a role. A guest who signs in from checkout returns to the selected stay. The backend enforces access to hotel operations. Availability and pricing come from inventory for the requested dates, with adjustments for occupancy, weekends and supported Indian national holidays.

## Run locally

Use Java 25, PostgreSQL, Node.js 22 or later, and npm. Maven Wrapper is included. Create a local PostgreSQL database named `bookhaven` and put your own settings in a `.env` file in the repository root.

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/bookhaven
DB_USERNAME=postgres
DB_PASSWORD=<your-local-database-password>
JWT_SECRET_KEY=<your-jwt-signing-secret>
FRONTEND_URL=http://localhost:5173
STRIPE_SECRET_KEY=<your-stripe-test-secret-key>
STRIPE_WEBHOOK_SECRET=<your-stripe-cli-signing-secret>
DEMO_DATA_ENABLED=true
```

Start the API and web app in separate terminals. Open [BookHaven locally](http://localhost:5173) once both are running.

```powershell
# Terminal 1, from the repository root
.\mvnw.cmd spring-boot:run
```

```powershell
# Terminal 2, from the repository root
cd frontend
npm ci
npm run dev
```

The Vite development server forwards `/api/v1` to port 8080. Set `BOOKHAVEN_API_PROXY_TARGET` before starting Vite if your API listens elsewhere. See the [frontend guide](frontend/README.md) for the routes and build commands.

### Demo accounts

Use a disposable local database for demo data. On startup, BookHaven can seed 10 owners, four guests, and 74 fictional hotels across all 28 Indian states and Delhi. The catalog photos illustrate the properties. Stay photos are from [Pexels](https://www.pexels.com/license/).

| Sign in as | Email or username | Local demo password |
| --- | --- | --- |
| Guest | `ishita.verma@bookhaven.demo` | `guest211` |
| Hotel Owner | `aarav.mehta@bookhaven.demo` | `owner211` |
| Hotel Manager | `admin@211` | `admin211` |

Set `DEMO_DATA_ENABLED=false` to skip catalog seeding. For a public environment, use a fresh database or remove previously seeded demo accounts, set unique `ADMIN_EMAIL` and `ADMIN_PASSWORD` values before first startup, and store credentials outside Git. Updating bootstrap settings does not rotate an existing account's password.

### Stripe test checkout

Install and authenticate the Stripe CLI, then forward webhooks to the local API.

```powershell
stripe listen --forward-to http://localhost:8080/api/v1/webhook/payment
```

Set `STRIPE_WEBHOOK_SECRET` to the signing secret printed by the listener and restart the backend if the secret changed. Sign in as a guest, select a room, add a traveler and continue to Stripe Checkout using Stripe test mode. Check booking history after returning to BookHaven. A signed Stripe webhook confirms payment.

## Build, test and deploy

| Task | Command |
| --- | --- |
| Backend tests | `.\mvnw.cmd test` from the repository root |
| Backend package | `.\mvnw.cmd package` from the repository root |
| Frontend build | `npm run build` from `frontend/` |
| Frontend lint | `npm run lint` from `frontend/` |

The backend suite covers application startup, inventory queries, hotel access rules, and weekday, weekend and holiday pricing. Start PostgreSQL and configure the local backend environment before running the suite.

Serve `frontend/dist/` over HTTPS. Configure the host to send app routes to `index.html` and proxy `/api/v1` to the Spring Boot service without stripping the prefix. Set `FRONTEND_URL` to the public web origin and register the public HTTPS `/api/v1/webhook/payment` endpoint in Stripe. Use the signing secret for that endpoint. For a public presentation, use Stripe test mode and a separate demo database with unique manager credentials.

## Repository layout

| Path | Contents |
| --- | --- |
| `frontend/` | React routes, UI components, API client, styles and catalog images |
| `src/main/java/app/aman/BookHaven/` | API controllers, security, services, persistence and pricing strategies |
| `src/main/resources/application.yaml` | Backend configuration |
| `src/test/` | Spring and unit tests |

The local API exposes [Swagger UI](http://localhost:8080/api/v1/swagger-ui.html) and the [OpenAPI specification](http://localhost:8080/api/v1/v3/api-docs).

## Contributing and license

See [CONTRIBUTING.md](CONTRIBUTING.md), the [Code of Conduct](CODE_OF_CONDUCT.md), and the [MIT License](LICENSE).

## Contact

Email `tester11aman@gmail.com` or see the [GitHub profile](https://github.com/JardaniJovonovich6).

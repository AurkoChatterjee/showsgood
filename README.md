# showsgood

Movie and concert ticket booking built with Spring Boot. Browse titles by city, pick showtimes, choose seats on a seat map and get a ticket. An admin panel manages events, showtimes and bookings.

**Stack:** Java 17, Spring Boot 3.4, Spring Security with JWT, Spring Data JPA (Hibernate), MySQL, plain HTML/CSS/JS frontend served by the same app.

## Run it

You need JDK 17 and Maven. MySQL is optional.

**With MySQL (default)**

1. Start MySQL. The `showsgood` database is created automatically on first run.
2. Set the password in `src/main/resources/application.properties`, or in PowerShell run `$env:DB_PASSWORD="yourpassword"` before starting.
3. Run `run.bat`, or `mvn spring-boot:run`.

**Without MySQL**

Run `run-h2.bat`. This uses an in-memory H2 database that resets on every restart.

**In IntelliJ**

Open the folder as a Maven project, let it import, then run `ShowsGoodApplication`. For the H2 option, add `-Dspring.profiles.active=h2` under VM options in the run configuration.

Then open http://localhost:8080.

## Demo logins

| Role  | Email                  | Password   |
|-------|------------------------|------------|
| User  | demo@showsgood.com     | Demo@123   |
| Admin | admin@showsgood.com    | Admin@123  |

Demo titles, venues and showtimes are created on first run. Showtimes are generated relative to today's date.

## Pages

| Page            | What it does                                              |
|-----------------|-----------------------------------------------------------|
| `index.html`    | Browse movies and concerts, filter by city, search        |
| `event.html`    | Event details and showtimes grouped by day                |
| `seats.html`    | Seat map, live availability, booking                      |
| `login.html`    | Log in or create an account                               |
| `bookings.html` | Your tickets, with cancellation                           |
| `admin.html`    | Stats, add events and showtimes, all bookings             |
| `creator.html`  | About the creator                                         |

## API

Public:

- `GET /api/events?type=MOVIE|CONCERT&city=&q=`
- `GET /api/events/{id}`
- `GET /api/events/{id}/shows?city=`
- `GET /api/shows/{id}` returns the show plus its taken seats
- `GET /api/cities`
- `POST /api/auth/register`, `POST /api/auth/login`

Needs a token (`Authorization: Bearer <token>`):

- `POST /api/bookings` with `{ "showId": 1, "seats": ["D5","D6"] }`
- `GET /api/bookings/my`
- `POST /api/bookings/{id}/cancel`

Admin only:

- `GET /api/admin/stats`, `GET /api/admin/bookings`
- `POST /api/admin/events`, `DELETE /api/admin/events/{id}`
- `POST /api/admin/shows`

## How seat booking works

Every held seat is a row in `booked_seats` with a unique constraint on (showtime, seat label). The booking service checks availability first, then flushes inside one transaction. If two people submit the same seat at the same moment, the database rejects the second insert and the API answers `409`. Cancelling deletes the seat rows, which frees them immediately. A booking is capped at 8 seats and cannot be made or cancelled once the show has started.

## Project layout

```
src/main/java/com/showsgood
  config/       security setup, JWT filter, demo data seeder
  controller/   auth, catalog, bookings, admin endpoints
  service/      JWT, catalog search, booking rules and stats
  model/        User, Event, Showtime, Booking, BookedSeat
  repository/   Spring Data repositories
  dto/          request and response records
  exception/    API errors and the global handler
src/main/resources
  application.properties        MySQL config
  application-h2.properties     in-memory profile
  static/                       the frontend
```

## Before deploying

Change `app.jwt.secret` in `application.properties` to a long random value and move the database password out of the file. Payment is simulated.

---

Created by Aurko Chatterjee. [LinkedIn](https://www.linkedin.com/in/aurko-chatterjee-083717288) · [GitHub](https://github.com/AurkoChatterjee)

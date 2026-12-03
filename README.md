# Bus Reservation Management System

A menu-driven Core Java console application for bus ticket booking, seat layout viewing, PNR tracking, cancellation with refund calculation, and CSV booking logging.

**Institution:** Uttaranchal Institute of Technology, Uttaranchal University, Dehradun  
**Programme:** B.Tech. CSE 6 (Batch-8)  
**Submitted by:** Namrata Khare (Roll No. 37) & Nawaneeth Jonnada (Roll No. 38)

## Features
1. **View All Available Buses** — Lists bus number, route, bus type, departure time, available seats, and fare.
2. **Search Bus by Destination** — Case-insensitive search for buses to a destination city.
3. **Check Seat Availability & Layout** — Displays a 4-column seat map (`[XX]` = Booked, `[01]` = Available).
4. **Book a Bus Ticket** — Validates bus number, seat availability, and passenger age (1–110), generates a unique PNR (`PNR1001`, `PNR1002`, ...), prints an e-ticket receipt, and appends the record to `bookings_log.csv`.
5. **Cancel a Booked Ticket** — Releases the seat, marks the ticket `CANCELLED`, and calculates an 85% refund.
6. **View Booking / PNR Status** — Displays a single e-ticket receipt by PNR or a table of all session bookings (`ALL`).
7. **Input Exception Handling** — Handles non-numeric input (`InputMismatchException`) without crashing.

## Default Buses Loaded
| Bus Number | Route | Type | Departure | Seats | Fare (Rs.) |
|---|---|---|---|---|---|
| `UK07-PA-1024` | Dehradun -> Delhi | Volvo AC | 21:30 | 20 | 850 |
| `UK07-PA-2048` | Dehradun -> Chandigarh | AC Seater | 07:00 | 20 | 480 |
| `UK07-PA-3091` | Dehradun -> Haridwar | Non-AC Deluxe | 09:15 | 20 | 160 |
| `UK07-PA-4112` | Dehradun -> Haldwani | AC Sleeper | 22:00 | 16 | 720 |
| `UK07-PA-5205` | Dehradun -> Jaipur | Volvo Sleeper | 19:45 | 16 | 1150 |

*(Pre-booked at startup: seats 1 and 2 on `UK07-PA-1024`, and seat 4 on `UK07-PA-2048`.)*

## Classes
- `BusReservationApp` — Main menu loop and user input handling.
- `ReservationManager` — Manages `busList`, `ticketList`, PNR counter, search, booking, cancellation, and CSV file logging.
- `Bus` — Stores bus details and seat availability in a `boolean[]` array.
- `Passenger` — Stores passenger name, age, gender, and phone number.
- `Ticket` — Stores PNR, bus details, passenger, seat number, fare, booking timestamp, and status.

## Compile and Run (JDK 11+)
```bash
javac BusReservationApp.java
java BusReservationApp
```

## Limitations & Future Scope
- Currently console-based with in-memory lists (`busList`, `ticketList`) and append-only `bookings_log.csv`.
- Can be extended with JDBC/MySQL persistence, a Swing/JavaFX/web UI, mobile number regex validation, and journey dates.

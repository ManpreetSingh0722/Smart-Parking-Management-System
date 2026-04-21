# Smart Parking Management System

A complete **Java desktop application** built using core Java concepts — Swing, JDBC, OOP, Collections, File I/O, Multithreading, and Exception Handling. No external frameworks or libraries required.

## Features

- Visual 5×5 parking lot grid (25 slots)
- Park vehicles and auto-generate tickets
- Exit processing with automatic billing (Rs.20/hr, 1-hour minimum)
- Real-time dashboard stats (Total / Available / Occupied / Revenue)
- Ticket history table with search and filter
- MySQL database integration via JDBC (optional — app works without it)
- File-based ticket logging to `parking_log.txt`
- Live clock in header

## Project Structure

```
src/
├── Vehicle.java            Model — vehicle entity
├── Ticket.java             Model — parking ticket with billing logic
├── ParkingSlot.java        Model — single parking slot
├── ParkingLot.java         Model — collection of 25 slots (ArrayList)
├── DBConnection.java       JDBC — MySQL singleton connection
├── TicketDAO.java          JDBC — insert and fetch tickets
├── FileLogger.java         File I/O — append tickets to log file
├── Theme.java              UI — shared color and font constants
├── SlotCell.java           UI — custom-painted parking slot panel
├── SidebarPanel.java       UI — left navigation sidebar
├── HeaderPanel.java        UI — top header with live clock
├── StatsPanel.java         UI — summary stat cards
├── ParkingLotPanel.java    UI — 5x5 parking grid
├── QuickActionsPanel.java  UI — park / exit forms
├── HistoryPanel.java       UI — ticket history table
├── SettingsPanel.java      UI — system configuration display
└── MainDashboard.java      Entry point — assembles UI and business logic
```

## How to Run

### Prerequisites
- Java 8 or later
- (Optional) MySQL with `parking_db` database

### Compile

```bash
javac -source 8 -target 8 -d out src/Vehicle.java src/Ticket.java src/ParkingSlot.java src/ParkingLot.java src/DBConnection.java src/FileLogger.java src/TicketDAO.java src/Theme.java src/SlotCell.java src/SidebarPanel.java src/HeaderPanel.java src/StatsPanel.java src/ParkingLotPanel.java src/QuickActionsPanel.java src/HistoryPanel.java src/SettingsPanel.java src/MainDashboard.java
```

### Run

```bash
java -cp out MainDashboard
```

### With MySQL (optional)

1. Create the database and table:
   ```bash
   mysql -u root -p < database_setup.sql
   ```
2. Update credentials in `src/DBConnection.java` if needed (default: `root/root`).
3. Add MySQL connector to classpath:
   ```bash
   java -cp out;path/to/mysql-connector-java.jar MainDashboard
   ```

> The app runs fine without MySQL — it just skips DB saves and logs tickets to `parking_log.txt` instead.

## Billing Logic

```
hours  = max(1, ceil(durationInMinutes / 60))
amount = hours × Rs.20
```

## OOP Concepts Demonstrated

| Concept | Where used |
|---|---|
| Encapsulation | Vehicle, Ticket, ParkingSlot |
| Composition | ParkingSlot has-a Ticket; ParkingLot has ArrayList\<ParkingSlot\> |
| Inheritance | All panels extend JPanel; MainDashboard extends JFrame |
| Collections | ArrayList in ParkingLot and ticket history |
| Exception Handling | All DB, file, and input operations |
| Multithreading | Swing Timer for live clock (thread-safe EDT) |
| JDBC | PreparedStatement, ResultSet in TicketDAO |
| File I/O | FileWriter + PrintWriter in FileLogger |

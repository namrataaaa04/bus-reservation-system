import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class BusReservationApp {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ReservationManager manager = new ReservationManager();
        int choice = 0;

        System.out.println("====================================================");
        System.out.println("       BUS RESERVATION MANAGEMENT SYSTEM            ");
        System.out.println("   Uttaranchal Institute of Technology (Batch-8)    ");
        System.out.println("====================================================");

        while (choice != 7) {
            printMenu();
            try {
                System.out.print("Enter your choice (1-7): ");
                choice = sc.nextInt();
                sc.nextLine(); // consume newline

                switch (choice) {
                    case 1:
                        manager.displayAllBuses();
                        break;

                    case 2:
                        System.out.print("Enter Destination City (e.g., Delhi, Chandigarh): ");
                        String dest = sc.nextLine();
                        manager.searchByDestination(dest);
                        break;

                    case 3:
                        System.out.print("Enter Bus Number (e.g., UK07-PA-1024): ");
                        String busNoCheck = sc.nextLine();
                        Bus b = manager.findBusByNumber(busNoCheck);
                        if (b != null) {
                            b.displaySeatLayout();
                        } else {
                            System.out.println("Bus not found. Please check the bus number.");
                        }
                        break;

                    case 4:
                        handleBooking(sc, manager);
                        break;

                    case 5:
                        System.out.print("Enter PNR Number to Cancel (e.g., PNR1001): ");
                        String cancelPnr = sc.nextLine();
                        manager.cancelTicket(cancelPnr);
                        break;

                    case 6:
                        System.out.print("Enter PNR Number (or type ALL to view all): ");
                        String query = sc.nextLine();
                        if (query.equalsIgnoreCase("ALL")) {
                            manager.viewAllBookings();
                        } else {
                            manager.viewTicketByPnr(query);
                        }
                        break;

                    case 7:
                        System.out.println("\nThank you for using Bus Reservation Management System. Safe travels!");
                        break;

                    default:
                        System.out.println("Invalid option! Please enter a number between 1 and 7.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter numeric values where required.");
                sc.nextLine(); // clear bad input
            }
        }
        sc.close();
    }

    private static void printMenu() {
        System.out.println("\n------------------ MAIN MENU ------------------");
        System.out.println(" 1. View All Available Buses");
        System.out.println(" 2. Search Bus by Destination");
        System.out.println(" 3. Check Seat Availability & Layout");
        System.out.println(" 4. Book a Bus Ticket");
        System.out.println(" 5. Cancel a Booked Ticket");
        System.out.println(" 6. View Booking / PNR Status");
        System.out.println(" 7. Exit");
        System.out.println("-----------------------------------------------");
    }

    private static void handleBooking(Scanner sc, ReservationManager manager) {
        manager.displayAllBuses();
        System.out.print("Enter Bus Number: ");
        String busNo = sc.nextLine();
        Bus selectedBus = manager.findBusByNumber(busNo);

        if (selectedBus == null) {
            System.out.println("Error: Bus not found.");
            return;
        }

        selectedBus.displaySeatLayout();
        System.out.print("Enter Seat Number to Book: ");
        int seatNo = sc.nextInt();
        sc.nextLine();

        if (!selectedBus.isSeatAvailable(seatNo)) {
            System.out.println("Seat is either invalid or already booked.");
            return;
        }

        System.out.print("Enter Passenger Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Passenger Age: ");
        int age = sc.nextInt();
        sc.nextLine();
        if (age <= 0 || age > 110) {
            System.out.println("Invalid age entered. Booking aborted.");
            return;
        }
        System.out.print("Enter Gender (M/F/Other): ");
        String gender = sc.nextLine();
        System.out.print("Enter 10-digit Mobile Number: ");
        String phone = sc.nextLine();

        Passenger passenger = new Passenger(name, age, gender, phone);
        Ticket ticket = manager.bookTicket(busNo, seatNo, passenger);
        if (ticket != null) {
            System.out.println("\nBooking Confirmed!");
            ticket.printReceipt();
        }
    }
}

class Bus {
    private String busNumber;
    private String source;
    private String destination;
    private String busType;
    private String departureTime;
    private int totalSeats;
    private double fare;
    private boolean[] seats; // true = booked, false = available

    public Bus(String busNumber, String source, String destination,
               String busType, String departureTime, int totalSeats, double fare) {
        this.busNumber = busNumber;
        this.source = source;
        this.destination = destination;
        this.busType = busType;
        this.departureTime = departureTime;
        this.totalSeats = totalSeats;
        this.fare = fare;
        this.seats = new boolean[totalSeats];
        Arrays.fill(this.seats, false);
    }

    public String getBusNumber() {
        return busNumber;
    }

    public String getSource() {
        return source;
    }

    public String getDestination() {
        return destination;
    }

    public String getRoute() {
        return source + " -> " + destination;
    }

    public String getBusType() {
        return busType;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public double getFare() {
        return fare;
    }

    public int getAvailableSeatCount() {
        int count = 0;
        for (boolean booked : seats) {
            if (!booked) {
                count++;
            }
        }
        return count;
    }

    public boolean isSeatAvailable(int seatNo) {
        if (seatNo < 1 || seatNo > totalSeats) {
            return false;
        }
        return !seats[seatNo - 1];
    }

    public boolean bookSeat(int seatNo) {
        if (isSeatAvailable(seatNo)) {
            seats[seatNo - 1] = true;
            return true;
        }
        return false;
    }

    public boolean cancelSeat(int seatNo) {
        if (seatNo >= 1 && seatNo <= totalSeats && seats[seatNo - 1]) {
            seats[seatNo - 1] = false;
            return true;
        }
        return false;
    }

    public void displaySeatLayout() {
        System.out.println("\n--- Seat Layout for Bus " + busNumber + " (" + getRoute() + ") ---");
        System.out.println("[XX] = Booked   [01] = Available\n");
        for (int i = 0; i < totalSeats; i++) {
            String label = seats[i] ? "[XX]" : String.format("[%02d]", i + 1);
            System.out.print(label + " ");
            if ((i + 1) % 4 == 2) {
                System.out.print("   "); // Aisle space
            }
            if ((i + 1) % 4 == 0) {
                System.out.println();
            }
        }
        if (totalSeats % 4 != 0) {
            System.out.println();
        }
        System.out.println("Available Seats: " + getAvailableSeatCount() + " / " + totalSeats);
    }
}

class Passenger {
    private String name;
    private int age;
    private String gender;
    private String phone;

    public Passenger(String name, int age, String gender, String phone) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return name + " (" + age + ", " + gender + ") | Ph: " + phone;
    }
}

class Ticket {
    private String pnrNumber;
    private String busNumber;
    private String route;
    private String departureTime;
    private Passenger passenger;
    private int seatNumber;
    private double farePaid;
    private String bookingTime;
    private String status; // CONFIRMED or CANCELLED

    public Ticket(String pnrNumber, Bus bus, Passenger passenger, int seatNumber) {
        this.pnrNumber = pnrNumber;
        this.busNumber = bus.getBusNumber();
        this.route = bus.getRoute();
        this.departureTime = bus.getDepartureTime();
        this.passenger = passenger;
        this.seatNumber = seatNumber;
        this.farePaid = bus.getFare();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        this.bookingTime = LocalDateTime.now().format(fmt);
        this.status = "CONFIRMED";
    }

    public String getPnrNumber() {
        return pnrNumber;
    }

    public String getBusNumber() {
        return busNumber;
    }

    public int getSeatNumber() {
        return seatNumber;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public double getFarePaid() {
        return farePaid;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public void printReceipt() {
        System.out.println("\n================================================");
        System.out.println("          UTTARAKHAND BUS RESERVATION           ");
        System.out.println("               E-TICKET RECEIPT                 ");
        System.out.println("================================================");
        System.out.printf(" PNR Number   : %s%n", pnrNumber);
        System.out.printf(" Status       : %s%n", status);
        System.out.printf(" Bus Number   : %s%n", busNumber);
        System.out.printf(" Route        : %s%n", route);
        System.out.printf(" Departure    : %s%n", departureTime);
        System.out.printf(" Seat Number  : %02d%n", seatNumber);
        System.out.printf(" Passenger    : %s%n", passenger.toString());
        System.out.printf(" Total Fare   : Rs. %.2f%n", farePaid);
        System.out.printf(" Booked On    : %s%n", bookingTime);
        System.out.println("================================================\n");
    }

    public String toFileRecord() {
        return pnrNumber + "," + busNumber + "," + route + "," + passenger.getName()
                + "," + seatNumber + "," + farePaid + "," + status + "," + bookingTime;
    }
}

class ReservationManager {
    private List<Bus> busList;
    private List<Ticket> ticketList;
    private int pnrCounter;

    public ReservationManager() {
        busList = new ArrayList<>();
        ticketList = new ArrayList<>();
        pnrCounter = 1001;
        loadDefaultBuses();
    }

    private void loadDefaultBuses() {
        busList.add(new Bus("UK07-PA-1024", "Dehradun", "Delhi", "Volvo AC", "21:30", 20, 850.0));
        busList.add(new Bus("UK07-PA-2048", "Dehradun", "Chandigarh", "AC Seater", "07:00", 20, 480.0));
        busList.add(new Bus("UK07-PA-3091", "Dehradun", "Haridwar", "Non-AC Deluxe", "09:15", 20, 160.0));
        busList.add(new Bus("UK07-PA-4112", "Dehradun", "Haldwani", "AC Sleeper", "22:00", 16, 720.0));
        busList.add(new Bus("UK07-PA-5205", "Dehradun", "Jaipur", "Volvo Sleeper", "19:45", 16, 1150.0));

        // Pre-book a couple of seats for realistic initial state
        busList.get(0).bookSeat(1);
        busList.get(0).bookSeat(2);
        busList.get(1).bookSeat(4);
    }

    public void displayAllBuses() {
        System.out.println("\n---------------------------------------------------------------------------------------");
        System.out.printf("%-14s %-24s %-15s %-10s %-10s %-8s%n",
                "Bus No", "Route", "Type", "Dept Time", "Seats Avl", "Fare");
        System.out.println("---------------------------------------------------------------------------------------");
        for (Bus b : busList) {
            System.out.printf("%-14s %-24s %-15s %-10s %02d/%-7d Rs.%.0f%n",
                    b.getBusNumber(), b.getRoute(), b.getBusType(),
                    b.getDepartureTime(), b.getAvailableSeatCount(),
                    b.getTotalSeats(), b.getFare());
        }
        System.out.println("---------------------------------------------------------------------------------------");
    }

    public Bus findBusByNumber(String busNo) {
        for (Bus b : busList) {
            if (b.getBusNumber().equalsIgnoreCase(busNo.trim())) {
                return b;
            }
        }
        return null;
    }

    public void searchByDestination(String destination) {
        boolean found = false;
        System.out.println("\nSearch Results for Destination: " + destination);
        System.out.println("---------------------------------------------------------------------------------------");
        for (Bus b : busList) {
            if (b.getDestination().equalsIgnoreCase(destination.trim())) {
                System.out.printf("%-14s %-24s %-15s %-10s Avl: %02d   Rs.%.0f%n",
                        b.getBusNumber(), b.getRoute(), b.getBusType(),
                        b.getDepartureTime(), b.getAvailableSeatCount(), b.getFare());
                found = true;
            }
        }
        if (!found) {
            System.out.println("No buses found for destination: " + destination);
        }
        System.out.println("---------------------------------------------------------------------------------------");
    }

    public Ticket bookTicket(String busNo, int seatNo, Passenger passenger) {
        Bus bus = findBusByNumber(busNo);
        if (bus == null) {
            System.out.println("Error: Bus number not found.");
            return null;
        }
        if (seatNo < 1 || seatNo > bus.getTotalSeats()) {
            System.out.println("Error: Invalid seat number. Choose between 1 and " + bus.getTotalSeats() + ".");
            return null;
        }
        if (!bus.isSeatAvailable(seatNo)) {
            System.out.println("Error: Seat " + seatNo + " is already booked. Please select another seat.");
            return null;
        }

        bus.bookSeat(seatNo);
        String pnr = "PNR" + (pnrCounter++);
        Ticket ticket = new Ticket(pnr, bus, passenger, seatNo);
        ticketList.add(ticket);
        saveTicketToFile(ticket);
        return ticket;
    }

    public boolean cancelTicket(String pnr) {
        for (Ticket t : ticketList) {
            if (t.getPnrNumber().equalsIgnoreCase(pnr.trim())) {
                if (t.getStatus().equals("CANCELLED")) {
                    System.out.println("This ticket is already cancelled.");
                    return false;
                }
                Bus bus = findBusByNumber(t.getBusNumber());
                if (bus != null) {
                    bus.cancelSeat(t.getSeatNumber());
                }
                t.setStatus("CANCELLED");
                System.out.println("Ticket " + t.getPnrNumber() + " cancelled successfully.");
                System.out.printf("Refund of Rs. %.2f will be processed within 3-5 working days.%n",
                        t.getFarePaid() * 0.85);
                return true;
            }
        }
        System.out.println("Error: No booking found with PNR " + pnr);
        return false;
    }

    public void viewTicketByPnr(String pnr) {
        for (Ticket t : ticketList) {
            if (t.getPnrNumber().equalsIgnoreCase(pnr.trim())) {
                t.printReceipt();
                return;
            }
        }
        System.out.println("No ticket found for PNR: " + pnr);
    }

    public void viewAllBookings() {
        if (ticketList.isEmpty()) {
            System.out.println("\nNo bookings recorded in this session yet.");
            return;
        }
        System.out.println("\n----------------------------------------------------------------------------------");
        System.out.printf("%-10s %-14s %-18s %-6s %-10s %-10s%n",
                "PNR", "Bus No", "Passenger", "Seat", "Fare", "Status");
        System.out.println("----------------------------------------------------------------------------------");
        for (Ticket t : ticketList) {
            System.out.printf("%-10s %-14s %-18s %02d     Rs.%-7.0f %-10s%n",
                    t.getPnrNumber(), t.getBusNumber(), t.getPassenger().getName(),
                    t.getSeatNumber(), t.getFarePaid(), t.getStatus());
        }
        System.out.println("----------------------------------------------------------------------------------");
    }

    private void saveTicketToFile(Ticket ticket) {
        try (FileWriter fw = new FileWriter("bookings_log.csv", true)) {
            fw.write(ticket.toFileRecord() + System.lineSeparator());
        } catch (IOException e) {
            System.out.println("Warning: Could not write booking to log file (" + e.getMessage() + ")");
        }
    }
}

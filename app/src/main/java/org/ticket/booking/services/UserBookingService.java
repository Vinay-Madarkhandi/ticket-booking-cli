package org.ticket.booking.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.ticket.booking.entities.Train;
import org.ticket.booking.entities.User;
import org.ticket.booking.utils.UserServiceUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserBookingService {
    private User user;

    private List<User> userList;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String USER_PATH = "localDB/user.json";

    // default constructor
    public UserBookingService() throws IOException {
        loadUser();
    }

    // constructor
    public UserBookingService(User user) throws IOException {
        this.user = user;
        loadUser();
    }

    // done
    public void loadUser() throws IOException {
        File userFile = new File(USER_PATH);
        // create parent dir and file with empty array if missing
        if (!userFile.exists()) {
            File parent = userFile.getParentFile();
            if (parent != null && !parent.exists())
                parent.mkdirs();
            objectMapper.writeValue(userFile, new ArrayList<User>());
        }

        List<User> read = objectMapper.readValue(userFile, new TypeReference<List<User>>() {
        });
        if (read == null)
            userList = new ArrayList<>();
        else
            userList = read;
    }

    // done
    public boolean loginUser() {

        if (this.user == null)
            return false;
        if (userList == null) {
            try {
                loadUser();
            } catch (IOException e) {
                return false;
            }
        }

        Optional<User> foundUser = userList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName())
                    && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();
        return foundUser.isPresent();
    }

    // done
    public void signUpUser(User user1) {
        try {
            if (userList == null)
                userList = new ArrayList<>();
            userList.add(user1);
            saveUserListToFile();
        } catch (IOException ignored) {
        }
    }

    // done
    public void saveUserListToFile() throws IOException {
        File usersFile = new File(USER_PATH);
        objectMapper.writeValue(usersFile, userList);
    }

    // done
    public void fetchBooking() {
        // Fetch the User booked tickets from database and display them
        // CRITICAL FIX: ALWAYS reload userList to get fresh data from database
        try {
            loadUser(); // Always reload to get latest data
        } catch (IOException e) {
            System.out.println("❌ Failed to load user data: " + e.getMessage());
            return;
        }

        Optional<User> userFetched = userList.stream().filter(user1 -> {
            return user1.getName().equals(user.getName())
                    && UserServiceUtil.checkPassword(user.getPassword(), user1.getHashedPassword());
        }).findFirst();

        if (userFetched.isPresent()) {
            User foundUser = userFetched.get();
            if (foundUser.getTickets() == null || foundUser.getTickets().isEmpty()) {
                System.out.println("\n╔════════════════════════════════════════════════════════════╗");
                System.out.println("║                   🎫 NO BOOKINGS FOUND                    ║");
                System.out.println("╚════════════════════════════════════════════════════════════╝");
                System.out.println("  You have no bookings yet. Book a seat to see tickets here!");
            } else {
                System.out.println("\n╔════════════════════════════════════════════════════════════╗");
                System.out.println("║          🎫  YOUR BOOKING TICKETS  🎫                     ║");
                System.out.println("╠════════════════════════════════════════════════════════════╣");
                System.out.println("║  Total Bookings: " + foundUser.getTickets().size()
                        + " ticket(s)                               ║");
                System.out.println("╚════════════════════════════════════════════════════════════╝");
                System.out.println();

                for (int i = 0; i < foundUser.getTickets().size(); i++) {
                    System.out.println("┌────────────────────────────────────────────────────────────┐");
                    System.out.println("│  Booking #" + (i + 1) + "                                              │");
                    System.out.println("├────────────────────────────────────────────────────────────┤");
                    System.out.println("│  " + foundUser.getTickets().get(i).getTicketInfo());
                    System.out.println("└────────────────────────────────────────────────────────────┘");
                    System.out.println();
                }
            }
        } else {
            System.out.println("\n╔════════════════════════════════════════════════════════════╗");
            System.out.println("║                      ⚠️  ERROR  ⚠️                         ║");
            System.out.println("╠════════════════════════════════════════════════════════════╣");
            System.out.println("║  User not found in database. Please login again.          ║");
            System.out.println("╚════════════════════════════════════════════════════════════╝");
        }
    }

    public Boolean cancelBooking(String ticketId) {
        // Done : Implement this method to cancelBooking of the specific user by

        if (user == null || ticketId == null)
            return Boolean.FALSE;
        if (userList == null) {
            try {
                loadUser();
            } catch (IOException e) {
                return Boolean.FALSE;
            }
        }

        Optional<User> match = userList.stream()
                .filter(u -> u.getName().equals(user.getName())
                        && UserServiceUtil.checkPassword(user.getPassword(), u.getHashedPassword()))
                .findFirst();

        if (!match.isPresent())
            return Boolean.FALSE;
        User found = match.get();
        if (found.getTickets() == null || found.getTickets().isEmpty())
            return Boolean.FALSE;

        // CRITICAL FIX: Remove only the FIRST matching ticket (not all duplicates)
        // This prevents accidentally deleting multiple tickets if duplicates exist
        boolean removed = false;
        for (int i = 0; i < found.getTickets().size(); i++) {
            if (ticketId.equals(found.getTickets().get(i).getTicketId())) {
                found.getTickets().remove(i);
                removed = true;
                break; // Stop after removing the first match
            }
        }

        if (removed) {
            try {
                saveUserListToFile();
            } catch (IOException e) {
                return Boolean.FALSE;
            }
        }
        return removed ? Boolean.TRUE : Boolean.FALSE;
    }

    public List<Train> getTrains(String source, String destination) {
        // todo : Implement this method to getTrains means to get available trains.
        try {
            TrainService trainService = new TrainService();
            return trainService.searchTrains(source, destination);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public List<List<Integer>> fetchSeats(Train train) {
        return train.getSeats();
    }

    public Boolean bookTrainSeat(Train train, int row, int seat) {
        // Book the train seat and persist changes to both train and user data
        List<List<Integer>> seats = train.getSeats();
        if (row < 0 || row >= seats.size() || seat < 0 || seat >= seats.get(row).size()) {
            return Boolean.FALSE; // Invalid row or seat number
        }

        // CRITICAL FIX: Check if user already has a booking for this exact seat
        if (user != null && userList != null) {
            Optional<User> match = userList.stream()
                    .filter(u -> u.getName().equals(user.getName())
                            && UserServiceUtil.checkPassword(user.getPassword(), u.getHashedPassword()))
                    .findFirst();

            if (match.isPresent()) {
                User foundUser = match.get();
                if (foundUser.getTickets() != null) {
                    // Check if user already has this exact train booked
                    boolean alreadyBooked = foundUser.getTickets().stream()
                            .anyMatch(ticket -> ticket.getTrain() != null
                                    && ticket.getTrain().getTrainNumber().equals(train.getTrainNumber()));
                    if (alreadyBooked) {
                        return Boolean.FALSE; // User already has a booking on this train
                    }
                }
            }
        }

        if (seats.get(row).get(seat) == 0) { // Assuming 0 indicates an available seat
            seats.get(row).set(seat, 1); // Mark the seat as booked
            train.setSeats(seats);

            // CRITICAL FIX: Persist train changes to database
            try {
                TrainService trainService = new TrainService();
                trainService.updateTrain(train);
                return Boolean.TRUE;
            } catch (IOException e) {
                // Rollback the in-memory change if persistence fails
                seats.get(row).set(seat, 0);
                train.setSeats(seats);
                return Boolean.FALSE;
            }
        } else {
            return Boolean.FALSE; // Seat already booked
        }
    }

    /**
     * Add a ticket to the logged-in user's booking list and persist to database
     * CRITICAL: This method updates the user in userList, not just the session user
     */
    public Boolean addTicketToUser(org.ticket.booking.entities.Ticket ticket) {
        if (user == null || ticket == null)
            return Boolean.FALSE;
        if (userList == null) {
            try {
                loadUser();
            } catch (IOException e) {
                return Boolean.FALSE;
            }
        }

        // Find the actual user in the userList and add ticket there
        Optional<User> match = userList.stream()
                .filter(u -> u.getName().equals(user.getName())
                        && UserServiceUtil.checkPassword(user.getPassword(), u.getHashedPassword()))
                .findFirst();

        if (!match.isPresent())
            return Boolean.FALSE;

        User foundUser = match.get();
        if (foundUser.getTickets() == null) {
            foundUser.setTickets(new ArrayList<>());
        }
        foundUser.getTickets().add(ticket);

        // REMOVED: No longer adding to session 'user' object to prevent duplicates
        // The session will be synced by calling getUserTickets() after this method

        try {
            saveUserListToFile();
            return Boolean.TRUE;
        } catch (IOException e) {
            return Boolean.FALSE;
        }
    }

    /**
     * Get the logged-in user's tickets from the database
     * Returns fresh data from the database, not the session cache
     */
    public List<org.ticket.booking.entities.Ticket> getUserTickets() {
        if (user == null)
            return new ArrayList<>();

        // CRITICAL FIX: ALWAYS reload to get fresh data from database
        try {
            loadUser();
        } catch (IOException e) {
            return new ArrayList<>();
        }

        // Find the user in the database and return their tickets
        Optional<User> match = userList.stream()
                .filter(u -> u.getName().equals(user.getName())
                        && UserServiceUtil.checkPassword(user.getPassword(), u.getHashedPassword()))
                .findFirst();

        if (!match.isPresent())
            return new ArrayList<>();

        User foundUser = match.get();
        if (foundUser.getTickets() == null)
            return new ArrayList<>();

        return foundUser.getTickets();
    }
}

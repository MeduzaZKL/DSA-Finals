package roomscheduling;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public final class RoomScheduleManager {
    private static final DateTimeFormatter REQUESTED_AT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss XXX");

    private static RoomScheduleManager instance;

    private final File databaseFile;
    private RoomReservation[] reservations = new RoomReservation[8];
    private int reservationCount;
    private RoomReservation[] pendingRequests = new RoomReservation[8];
    private int pendingCount;
    private RoomReservation[] approvedQueue = new RoomReservation[8];
    private int approvedCount;
    private long nextId = 1;

    public static RoomScheduleManager getInstance() throws IOException {
        if (instance == null) {
            instance = new RoomScheduleManager();
        }
        return instance;
    }

    private RoomScheduleManager() throws IOException {
        databaseFile = findDatabaseFile();
        File databaseFolder = databaseFile.getParentFile();
        if (databaseFolder != null && !databaseFolder.exists() && !databaseFolder.mkdirs()) {
            throw new IOException("Unable to create database folder: " + databaseFolder);
        }
        if (!databaseFile.exists() && !databaseFile.createNewFile()) {
            throw new IOException("Unable to create database file: " + databaseFile);
        }
        loadReservations();
    }

    private File findDatabaseFile() throws IOException {
        File currentDirectory = new File(System.getProperty("user.dir")).getAbsoluteFile();
        while (currentDirectory != null) {
            File databaseFolder = new File(
                    currentDirectory, "DSA-Finals/Java/src/authentication/Database");
            if (databaseFolder.isDirectory()) {
                return new File(databaseFolder, "room_reservations.txt");
            }

            databaseFolder = new File(
                    currentDirectory, "Java/src/authentication/Database");
            if (databaseFolder.isDirectory()) {
                return new File(databaseFolder, "room_reservations.txt");
            }

            databaseFolder = new File(
                    currentDirectory, "src/authentication/Database");
            if (databaseFolder.isDirectory()) {
                return new File(databaseFolder, "room_reservations.txt");
            }

            currentDirectory = currentDirectory.getParentFile();
        }

        throw new IOException("Could not find the Java/src/authentication/Database folder.");
    }

    public RoomReservation submitRequest(String studentName, String studentId,
            String room, String date, String timeSlot, String attendees, String purpose)
            throws IOException {
        checkForUnsupportedCharacters(studentName);
        checkForUnsupportedCharacters(studentId);
        checkForUnsupportedCharacters(room);
        checkForUnsupportedCharacters(date);
        checkForUnsupportedCharacters(timeSlot);
        checkForUnsupportedCharacters(attendees);
        checkForUnsupportedCharacters(purpose);

        RoomReservation reservation = new RoomReservation(
                nextId, studentName, studentId, room, date, timeSlot, attendees,
                purpose, "PENDING", OffsetDateTime.now().format(REQUESTED_AT_FORMAT));

        RoomReservation[] updatedReservations = copyAndGrow(reservations, reservationCount + 1);
        updatedReservations[reservationCount] = reservation;
        saveReservations(updatedReservations, reservationCount + 1);

        reservations = updatedReservations;
        reservationCount++;
        addPendingRequest(reservation);
        nextId++;
        return reservation;
    }

    public RoomReservation[] getPendingRequests() {
        return copyItems(pendingRequests, pendingCount);
    }

    public RoomReservation[] getApprovedQueue() {
        return copyItems(approvedQueue, approvedCount);
    }

    public RoomReservation approvePendingRequest(int pendingIndex) throws IOException {
        if (pendingIndex < 0 || pendingIndex >= pendingCount) {
            throw new IndexOutOfBoundsException("Pending request index: " + pendingIndex);
        }

        RoomReservation pending = pendingRequests[pendingIndex];
        RoomReservation approved = pending.withStatus("APPROVED");
        RoomReservation[] updatedReservations = copyItems(reservations, reservationCount);
        int reservationIndex = findReservationIndex(pending.getId());
        updatedReservations[reservationIndex] = approved;
        saveReservations(updatedReservations, reservationCount);

        reservations = updatedReservations;
        removePendingRequest(pendingIndex);
        addApprovedReservation(approved);
        return approved;
    }

    private void loadReservations() throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(databaseFile))) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty() || line.trim().startsWith("#")) {
                    continue;
                }

                String[] fields = line.split(",", -1);
                if (fields.length < 10) {
                    throw new IOException("Invalid reservation at line " + lineNumber
                            + ": expected at least 10 comma-separated fields.");
                }

                try {
                    long id = Long.parseLong(fields[0]);
                    RoomReservation reservation = new RoomReservation(
                            id, fields[1], fields[2], fields[3], fields[4], fields[5],
                            fields[6], fields[7], fields[8], fields[9]);
                    addReservation(reservation);
                    nextId = Math.max(nextId, id + 1);
                    if ("PENDING".equals(reservation.getStatus())) {
                        addPendingRequest(reservation);
                    } else if ("APPROVED".equals(reservation.getStatus())) {
                        addApprovedReservation(reservation);
                    } else {
                        throw new IOException("Unknown reservation status at line " + lineNumber
                                + ": " + reservation.getStatus());
                    }
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid reservation ID at line " + lineNumber, e);
                }
            }
        }
    }

    private void saveReservations(RoomReservation[] rows, int count) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(databaseFile, false))) {
            writer.write("# id,studentName,studentId,room,date,timeSlot,attendees,purpose,status,requestedAt");
            writer.newLine();
            for (int i = 0; i < count; i++) {
                RoomReservation reservation = rows[i];
                writer.write(reservation.getId() + ","
                        + reservation.getStudentName() + ","
                        + reservation.getStudentId() + ","
                        + reservation.getRoom() + ","
                        + reservation.getDate() + ","
                        + reservation.getTimeSlot() + ","
                        + reservation.getAttendees() + ","
                        + reservation.getPurpose() + ","
                        + reservation.getStatus() + ","
                        + reservation.getRequestedAt());
                writer.newLine();
            }
        }
    }

    private int findReservationIndex(long id) {
        for (int i = 0; i < reservationCount; i++) {
            if (reservations[i].getId() == id) {
                return i;
            }
        }
        throw new IllegalStateException("Reservation not found: " + id);
    }

    private void addReservation(RoomReservation reservation) {
        if (reservationCount == reservations.length) {
            reservations = copyAndGrow(reservations, reservations.length * 2);
        }
        reservations[reservationCount++] = reservation;
    }

    private void addPendingRequest(RoomReservation reservation) {
        if (pendingCount == pendingRequests.length) {
            pendingRequests = copyAndGrow(pendingRequests, pendingRequests.length * 2);
        }
        pendingRequests[pendingCount++] = reservation;
    }

    private void removePendingRequest(int index) {
        for (int i = index; i < pendingCount - 1; i++) {
            pendingRequests[i] = pendingRequests[i + 1];
        }
        pendingRequests[--pendingCount] = null;
    }

    private void addApprovedReservation(RoomReservation reservation) {
        if (approvedCount == approvedQueue.length) {
            approvedQueue = copyAndGrow(approvedQueue, approvedQueue.length * 2);
        }
        approvedQueue[approvedCount++] = reservation;
    }

    private static RoomReservation[] copyItems(RoomReservation[] items, int count) {
        RoomReservation[] copy = new RoomReservation[count];
        for (int i = 0; i < count; i++) {
            copy[i] = items[i];
        }
        return copy;
    }

    private static RoomReservation[] copyAndGrow(RoomReservation[] items, int minimumSize) {
        int newSize = items.length;
        while (newSize < minimumSize) {
            newSize *= 2;
        }
        RoomReservation[] copy = new RoomReservation[newSize];
        for (int i = 0; i < items.length; i++) {
            copy[i] = items[i];
        }
        return copy;
    }

    private static void checkForUnsupportedCharacters(String value) {
        if (value.contains(",") || value.contains("\n") || value.contains("\r")) {
            throw new IllegalArgumentException("Commas and line breaks cannot be saved in reservation fields.");
        }
    }
}

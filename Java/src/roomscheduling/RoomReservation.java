package roomscheduling;

public final class RoomReservation {
    private final long id;
    private final String studentName;
    private final String studentId;
    private final String room;
    private final String date;
    private final String timeSlot;
    private final String attendees;
    private final String purpose;
    private final String status;
    private final String requestedAt;
    private final String approvedAt;

    RoomReservation(long id, String studentName, String studentId, String room,
            String date, String timeSlot, String attendees, String purpose,
            String status, String requestedAt, String approvedAt) {
        this.id = id;
        this.studentName = studentName;
        this.studentId = studentId;
        this.room = room;
        this.date = date;
        this.timeSlot = timeSlot;
        this.attendees = attendees;
        this.purpose = purpose;
        this.status = status;
        this.requestedAt = requestedAt;
        this.approvedAt = approvedAt;
    }

    public long getId() {
        return id;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getRoom() {
        return room;
    }

    public String getDate() {
        return date;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public String getAttendees() {
        return attendees;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getStatus() {
        return status;
    }

    public String getRequestedAt() {
        return requestedAt;
    }

    public String getApprovedAt() {
        return approvedAt;
    }

    RoomReservation withStatus(String newStatus, String newApprovedAt) {
        return new RoomReservation(id, studentName, studentId, room, date,
                timeSlot, attendees, purpose, newStatus, requestedAt, newApprovedAt);
    }
}

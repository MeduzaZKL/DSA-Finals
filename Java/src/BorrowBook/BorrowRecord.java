package BorrowBook;

/**
 *
 * @author Franzen Tabernilla
 */

public class BorrowRecord {
    private final String recordId, studentNumber, fullName, phone,
            bookId, bookTitle, borrowDate, returnDate;
    private String status; 

    public BorrowRecord(String recordId, String studentNumber, String fullName, String phone,
                        String bookId, String bookTitle, String borrowDate,
                        String returnDate, String status) {
        this.recordId = recordId;
        this.studentNumber = studentNumber;
        this.fullName = fullName;
        this.phone = phone;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public String getRecordId() { return recordId; }
    public String getStudentNumber() { return studentNumber; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getBookId() { return bookId; }
    public String getBookTitle() { return bookTitle; }
    public String getBorrowDate() { return borrowDate; }
    public String getReturnDate() { return returnDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isActive() {
        return status.equals("PENDING") || status.equals("APPROVED");
    }

    public String toFileString() {
        return String.join("|", recordId, studentNumber, fullName, phone,
                bookId, bookTitle, borrowDate, returnDate, status);
    }

    public static BorrowRecord fromFileString(String line) {
        String[] p = line.split("\\|");
        if (p.length != 9) return null;
        return new BorrowRecord(p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8]);
    }
}

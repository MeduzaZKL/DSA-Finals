package BorrowBook;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

/**
 *
 * @author Franzen Tabernilla
 */

public class BorrowManager {
    private static final String FILE_PATH = "Database/borrowed_books.txt";

    public Queue<BorrowRecord> getPendingQueue() {
    load();
    Queue<BorrowRecord> queue = new LinkedList<>();
    for (BorrowRecord r : records)
        if (r.getStatus().equals("PENDING")) queue.add(r);
    return queue;
}

    private static final int MAX_ACTIVE_BOOKS = 3;
    private final ArrayList<BorrowRecord> records = new ArrayList<>();

    public BorrowManager() { load(); }

    private void load() {
        records.clear();
        File file = new File(FILE_PATH);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                BorrowRecord r = BorrowRecord.fromFileString(line);
                if (r != null) records.add(r);
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void save() {
        File file = new File(FILE_PATH);
        if (file.getParentFile() != null) file.getParentFile().mkdirs();
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (BorrowRecord r : records) pw.println(r.toFileString());
        } catch (IOException e) { e.printStackTrace(); }
    }

    private String clean(String s) { return s.trim().replace("|", " "); }

    private String nextId() {
        int max = 0;
        for (BorrowRecord r : records) {
            try { max = Math.max(max, Integer.parseInt(r.getRecordId().substring(1))); }
            catch (Exception ignored) { }
        }
        return "B" + String.format("%03d", max + 1);
    }

   
    public String submitRequest(String studentNumber, String fullName, String phone,
                                String bookId, String bookTitle,
                                LocalDate borrowDate, LocalDate returnDate) {
        load(); 

        studentNumber = clean(studentNumber);
        bookId = clean(bookId);

        int active = 0;
        for (BorrowRecord r : records) {
            if (!r.getStudentNumber().equalsIgnoreCase(studentNumber) || !r.isActive()) continue;
            if (r.getBookId().equalsIgnoreCase(bookId))
                return "You already have an active request for this book.";
            active++;
        }
        if (active >= MAX_ACTIVE_BOOKS)
            return "You can only borrow up to " + MAX_ACTIVE_BOOKS + " books at a time.";

        records.add(new BorrowRecord(nextId(), studentNumber, clean(fullName), clean(phone),
                bookId, clean(bookTitle), borrowDate.toString(), returnDate.toString(), "PENDING"));
        save();
        return null;
    }

    public ArrayList<BorrowRecord> getRecordsByStudent(String studentNumber) {
        load();
        ArrayList<BorrowRecord> result = new ArrayList<>();
        for (BorrowRecord r : records)
            if (r.getStudentNumber().equalsIgnoreCase(studentNumber)) result.add(r);
        return result;
    }

    
    public ArrayList<BorrowRecord> getAllRecords() {
        load();
        return new ArrayList<>(records);
    }

   
    public boolean updateStatus(String recordId, String newStatus) {
        load();
        for (BorrowRecord r : records) {
            if (r.getRecordId().equals(recordId)) {
                r.setStatus(newStatus);
                save();
                return true;
            }
        }
        return false;
    }
}

package BorrowBook;

import java.io.*;
import java.time.LocalDate;
import datastructures.Queue;

public class BorrowManager {
    private static final String FILE_PATH = "Database/borrowed_books.txt";
    private static final int MAX_ACTIVE_BOOKS = 3;
    private BorrowRecord[] records = new BorrowRecord[8];
    private int size;

    public BorrowManager() { load(); }
    private void load() {
        size = 0; File file = new File(FILE_PATH); if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line; while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue; BorrowRecord r = BorrowRecord.fromFileString(line);
                if (r != null) addRecord(r);
            }
        } catch (IOException e) { e.printStackTrace(); }
    }
    private void save() {
        File file = new File(FILE_PATH); 
        if (file.getParentFile() != null) file.getParentFile().mkdirs();
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) { for (int i=0;i<size;i++) pw.println(records[i].toFileString()); }
        catch (IOException e) { e.printStackTrace(); }
    }
    private void addRecord(BorrowRecord record) { 
        if (size == records.length) resize(records.length * 2); records[size++] = record; }

    private void resize(int capacity) { 
        BorrowRecord[] copy = new BorrowRecord[capacity]; for(int i=0;i<size;i++) copy[i]=records[i]; records=copy; }
    private String clean(String s) { 
        return s == null ? "" : s.trim().replace("|", " "); }

    private String nextId() { 
        int max=0; for(int i=0;i<size;i++) { String id=records[i].getRecordId(); try { max=Math.max(max,Integer.parseInt(id.substring(1))); } catch (RuntimeException ignored) { } } return "B" + String.format("%03d",max+1); }
    
    public String submitRequest(String studentNumber,String fullName,String phone,String bookId,String bookTitle,LocalDate borrowDate,LocalDate returnDate) {
        load(); studentNumber=clean(studentNumber); bookId=clean(bookId); int active=0;
        for(int i=0;i<size;i++){ BorrowRecord r=records[i]; 
            if(!r.getStudentNumber().equalsIgnoreCase(studentNumber)||!r.isActive()) continue; if(r.getBookId().equalsIgnoreCase(bookId)) return "You already have an active request for this book."; active++; }
                if(active>=MAX_ACTIVE_BOOKS) return "You can only borrow up to " + MAX_ACTIVE_BOOKS + " books at a time.";
                    addRecord(new BorrowRecord(nextId(),studentNumber,clean(fullName),clean(phone),bookId,clean(bookTitle),borrowDate.toString(),returnDate.toString(),"PENDING")); save(); return null;
    }

    public BorrowRecord[] getPendingQueue() { load(); Queue<BorrowRecord> q=new Queue<>(); for(int i=0;i<size;i++) if("PENDING".equals(records[i].getStatus())) q.enqueue(records[i]); BorrowRecord[] result=new BorrowRecord[q.size()]; return q.toArray(result); }
    public BorrowRecord[] getRecordsByStudent(String studentNumber) { load(); int count=0; for(int i=0;i<size;i++) if(records[i].getStudentNumber().equalsIgnoreCase(studentNumber)) count++; BorrowRecord[] result=new BorrowRecord[count]; int p=0; for(int i=0;i<size;i++) if(records[i].getStudentNumber().equalsIgnoreCase(studentNumber)) result[p++]=records[i]; return result; }
    public BorrowRecord[] getAllRecords() { load(); BorrowRecord[] result=new BorrowRecord[size]; for(int i=0;i<size;i++) result[i]=records[i]; return result; }
    public boolean updateStatus(String recordId,String newStatus) { load(); for(int i=0;i<size;i++) if(records[i].getRecordId().equals(recordId)){ records[i].setStatus(newStatus); save(); return true; } return false; }
}

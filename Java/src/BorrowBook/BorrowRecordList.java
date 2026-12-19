package BorrowBook;

public class BorrowRecordList {
    private BorrowRecord[] data = new BorrowRecord[10];
    private int size = 0;

    public void add(BorrowRecord r) {
        if (size == data.length) grow();
        data[size++] = r;
    }

    public BorrowRecord get(int index) { return data[index]; }

    public int size() { return size; }

    public void clear() {
        data = new BorrowRecord[10];
        size = 0;
    }

    private void grow() {
        BorrowRecord[] bigger = new BorrowRecord[data.length * 2];
        for (int i = 0; i < size; i++) bigger[i] = data[i];
        data = bigger;
    }
}
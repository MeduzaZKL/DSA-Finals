package dashboard;

public class BookArray {
    private Book[] items;
    private int size;

    public BookArray() {
        this(8);
    }

    public BookArray(int initialCapacity) {
        if (initialCapacity < 1) initialCapacity = 1;
        items = new Book[initialCapacity];
        size = 0;
    }

    public void add(Book book) {
        if (book == null) throw new IllegalArgumentException("Book cannot be null.");
        if (size == items.length) resize(items.length * 2);
        items[size++] = book;
    }

    private void resize(int newCapacity) {
        Book[] larger = new Book[newCapacity];
        for (int i = 0; i < size; i++) larger[i] = items[i];
        items = larger;
    }

    public Book get(int index) {
        checkIndex(index);
        return items[index];
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public Book[] toArray() {
        Book[] copy = new Book[size];
        for (int i = 0; i < size; i++) copy[i] = items[i];
        return copy;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        }
    }
}
